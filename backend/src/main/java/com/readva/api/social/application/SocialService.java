package com.readva.api.social.application;

import com.readva.api.account.application.ReaderAccountService;
import com.readva.api.account.domain.ReaderAccount;
import com.readva.api.account.infrastructure.ReaderAccountRepository;
import com.readva.api.reading.domain.ReadingActivity;
import com.readva.api.reading.infrastructure.ReadingActivityRepository;
import com.readva.api.shared.domain.ForbiddenException;
import com.readva.api.shared.domain.InvalidRequestException;
import com.readva.api.shared.domain.ResourceNotFoundException;
import com.readva.api.social.domain.SocialComment;
import com.readva.api.social.domain.SocialFollow;
import com.readva.api.social.domain.SocialLike;
import com.readva.api.social.infrastructure.SocialCommentRepository;
import com.readva.api.social.infrastructure.SocialFollowRepository;
import com.readva.api.social.infrastructure.SocialLikeRepository;
import java.util.ArrayList;
import java.util.List;
import java.util.Locale;
import java.time.LocalDate;
import java.util.UUID;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
public class SocialService {
    private final ReaderAccountService accounts;
    private final ReaderAccountRepository accountRepository;
    private final ReadingActivityRepository activityRepository;
    private final SocialFollowRepository followRepository;
    private final SocialLikeRepository likeRepository;
    private final SocialCommentRepository commentRepository;

    public SocialService(ReaderAccountService accounts, ReaderAccountRepository accountRepository,
            ReadingActivityRepository activityRepository, SocialFollowRepository followRepository,
            SocialLikeRepository likeRepository, SocialCommentRepository commentRepository) {
        this.accounts = accounts; this.accountRepository = accountRepository; this.activityRepository = activityRepository;
        this.followRepository = followRepository; this.likeRepository = likeRepository; this.commentRepository = commentRepository;
    }

    @Transactional(readOnly = true)
    public List<SocialView.User> search(UUID readerId, String query) {
        String prefix = query == null ? "" : query.trim().replaceFirst("^@", "").toLowerCase(Locale.ROOT);
        if (prefix.length() < 2) return List.of();
        return accountRepository.findTop20ByUsernameStartingWithIgnoreCaseAndIdNotOrderByUsernameAsc(prefix, readerId)
                .stream().map(user -> userView(user, readerId)).toList();
    }

    @Transactional(readOnly = true)
    public List<SocialView.User> following(UUID readerId) {
        return followRepository.findAllByFollower_Id(readerId).stream()
                .map(follow -> accountRepository.findById(follow.getFollowedId()).orElseThrow())
                .map(user -> userView(user, readerId)).toList();
    }

    @Transactional
    public SocialView.User follow(UUID readerId, UUID targetId) {
        if (readerId.equals(targetId)) throw new InvalidRequestException("Você não pode seguir a si mesmo.");
        ReaderAccount reader = accounts.findById(readerId);
        ReaderAccount target = accounts.findById(targetId);
        if (followRepository.findByFollower_IdAndFollowed_Id(readerId, targetId).isEmpty()) {
            followRepository.save(new SocialFollow(reader, target));
        }
        return userView(target, readerId);
    }

    @Transactional
    public void unfollow(UUID readerId, UUID targetId) {
        followRepository.findByFollower_IdAndFollowed_Id(readerId, targetId).ifPresent(followRepository::delete);
    }

    @Transactional(readOnly = true)
    public List<SocialView.Post> feed(UUID readerId) {
        List<UUID> authors = new ArrayList<>();
        authors.add(readerId);
        followRepository.findAllByFollower_Id(readerId).stream().map(f -> f.getFollowedId()).forEach(authors::add);
        return activityRepository.findTop100ByReader_IdInAndSharedToFeedTrueOrderByCreatedAtDesc(authors).stream()
                .map(activity -> post(activity, readerId)).toList();
    }

    @Transactional(readOnly = true)
    public List<SocialView.Post> followedReadersWeeklyFeed(UUID readerId, LocalDate weekStart, LocalDate weekEnd) {
        List<UUID> followedReaders = followRepository.findAllByFollower_Id(readerId).stream()
                .map(SocialFollow::getFollowedId)
                .toList();
        if (followedReaders.isEmpty()) return List.of();
        return activityRepository
                .findTop500ByReader_IdInAndSharedToFeedTrueAndOccurredOnBetweenOrderByCreatedAtDesc(
                        followedReaders, weekStart, weekEnd)
                .stream()
                .map(activity -> post(activity, readerId))
                .toList();
    }

    @Transactional
    public void setSharing(UUID readerId, String clientId, boolean shared, String caption) {
        ReadingActivity activity = activityRepository.findByReader_IdAndClientId(readerId, clientId)
                .orElseThrow(() -> new ResourceNotFoundException("Registro de leitura não encontrado."));
        String publicCaption = caption == null ? "" : caption.trim().replaceAll("\\s+", " ");
        activity.updateSharing(shared, publicCaption.isEmpty() ? null : publicCaption);
    }

    @Transactional
    public SocialView.Post toggleLike(UUID readerId, String clientId) {
        ReadingActivity activity = visibleActivity(readerId, clientId);
        if (likeRepository.existsByReader_IdAndActivity_Id(readerId, activity.getId())) {
            likeRepository.deleteByReader_IdAndActivity_Id(readerId, activity.getId());
        } else {
            likeRepository.save(new SocialLike(accounts.findById(readerId), activity));
        }
        return post(activity, readerId);
    }

    @Transactional
    public SocialView.Post comment(UUID readerId, String clientId, String content) {
        ReadingActivity activity = visibleActivity(readerId, clientId);
        String normalized = content == null ? "" : content.trim().replaceAll("\\s+", " ");
        if (normalized.isEmpty() || normalized.length() > 500) throw new InvalidRequestException("O comentário precisa ter de 1 a 500 caracteres.");
        commentRepository.save(new SocialComment(accounts.findById(readerId), activity, normalized));
        return post(activity, readerId);
    }

    private ReadingActivity visibleActivity(UUID readerId, String clientId) {
        List<UUID> authors = new ArrayList<>();
        authors.add(readerId);
        followRepository.findAllByFollower_Id(readerId).stream().map(f -> f.getFollowedId()).forEach(authors::add);
        ReadingActivity activity = activityRepository.findByReader_IdInAndClientId(authors, clientId)
                .orElseThrow(() -> new ResourceNotFoundException("Publicação não encontrada."));
        if (!activity.isSharedToFeed()) throw new ForbiddenException("Essa leitura não está compartilhada no feed.");
        if (!activity.getReaderId().equals(readerId)
                && followRepository.findByFollower_IdAndFollowed_Id(readerId, activity.getReaderId()).isEmpty()) {
            throw new ForbiddenException("Siga este leitor para interagir com a publicação.");
        }
        return activity;
    }

    private SocialView.User userView(ReaderAccount user, UUID readerId) {
        return new SocialView.User(user.getId(), user.getUsername(), user.getDisplayName(),
                followRepository.findByFollower_IdAndFollowed_Id(readerId, user.getId()).isPresent(),
                followRepository.countByFollowed_Id(user.getId()), followRepository.countByFollower_Id(user.getId()));
    }

    private SocialView.Post post(ReadingActivity activity, UUID readerId) {
        List<SocialView.Comment> comments = commentRepository.findTop20ByActivity_IdOrderByCreatedAtAsc(activity.getId())
                .stream().map(comment -> new SocialView.Comment(comment.getId(), comment.getAuthorName(),
                        comment.getUsername(), comment.getContent(), comment.getCreatedAt())).toList();
        return new SocialView.Post(activity.getClientId(), activity.getReaderId(),
                accounts.findById(activity.getReaderId()).getUsername(), activity.getReaderName(),
                activity.getBookTitle(), activity.getBookAuthor(), activity.getPagesRead(), activity.getMinutesRead(),
                activity.getSharedNote(), activity.getOccurredOn(), activity.getCreatedAt(),
                likeRepository.countByActivity_Id(activity.getId()),
                likeRepository.existsByReader_IdAndActivity_Id(readerId, activity.getId()), comments);
    }
}

package com.readva.api.community.application;

import com.readva.api.account.application.ReaderAccountService;
import com.readva.api.account.domain.ReaderAccount;
import com.readva.api.community.domain.ReadingClub;
import com.readva.api.community.domain.ReadingClubMember;
import com.readva.api.community.domain.ReadingClubMessage;
import com.readva.api.community.infrastructure.ReadingClubMemberRepository;
import com.readva.api.community.infrastructure.ReadingClubMessageRepository;
import com.readva.api.community.infrastructure.ReadingClubRepository;
import com.readva.api.billing.application.SubscriptionAccessService;
import com.readva.api.shared.domain.ForbiddenException;
import com.readva.api.shared.domain.ConflictException;
import com.readva.api.shared.domain.InvalidRequestException;
import com.readva.api.shared.domain.ResourceNotFoundException;
import java.security.SecureRandom;
import java.time.LocalDate;
import java.time.temporal.ChronoUnit;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.Locale;
import java.util.UUID;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
public class ReadingClubService {
    private static final String INVITE_CHARACTERS = "ABCDEFGHJKLMNPQRSTUVWXYZ23456789";
    private static final long FREE_CLUB_LIMIT = 3;
    private static final SecureRandom RANDOM = new SecureRandom();

    private final ReadingClubRepository clubRepository;
    private final ReadingClubMemberRepository memberRepository;
    private final ReadingClubMessageRepository messageRepository;
    private final ReaderAccountService readerAccountService;
    private final SubscriptionAccessService subscriptionAccessService;

    public ReadingClubService(
            ReadingClubRepository clubRepository,
            ReadingClubMemberRepository memberRepository,
            ReadingClubMessageRepository messageRepository,
            ReaderAccountService readerAccountService,
            SubscriptionAccessService subscriptionAccessService) {
        this.clubRepository = clubRepository;
        this.memberRepository = memberRepository;
        this.messageRepository = messageRepository;
        this.readerAccountService = readerAccountService;
        this.subscriptionAccessService = subscriptionAccessService;
    }

    @Transactional
    public ReadingClubView create(
            UUID readerId,
            String name,
            String bookTitle,
            String bookAuthor,
            int totalPages,
            LocalDate finishBy) {
        requireClubCapacity(readerId);
        ReaderAccount reader = readerAccountService.findById(readerId);
        ReadingClub club = clubRepository.saveAndFlush(new ReadingClub(
                generateInviteCode(),
                normalize(name, "nome do clube", 80),
                normalize(bookTitle, "título do livro", 240),
                normalize(bookAuthor, "autor", 160),
                totalPages,
                finishBy,
                reader));
        memberRepository.save(new ReadingClubMember(club, reader));
        return viewFor(club, readerId);
    }

    @Transactional
    public ReadingClubView join(UUID readerId, String inviteCode) {
        ReaderAccount reader = readerAccountService.findById(readerId);
        String normalizedCode = normalize(inviteCode, "código de convite", 12)
                .toUpperCase(Locale.ROOT);
        ReadingClub club = clubRepository.findByInviteCodeIgnoreCase(normalizedCode)
                .orElseThrow(() -> new ResourceNotFoundException("Não encontramos esse clube."));
        if (memberRepository.findByClub_IdAndReader_Id(club.getId(), readerId).isEmpty()) {
            requireClubCapacity(readerId);
            memberRepository.save(new ReadingClubMember(club, reader));
        }
        return viewFor(club, readerId);
    }

    @Transactional(readOnly = true)
    public List<ReadingClubView> list(UUID readerId) {
        return memberRepository.findAllByReader_IdOrderByJoinedAtDesc(readerId).stream()
                .map(membership -> viewFor(membership.getClubId(), readerId))
                .toList();
    }

    @Transactional(readOnly = true)
    public ReadingClubView get(UUID readerId, UUID clubId) {
        return viewFor(clubId, readerId);
    }

    @Transactional
    public ReadingClubView updateProgress(
            UUID readerId, UUID clubId, int currentPage, boolean shareProgress) {
        ReadingClub club = requireClub(clubId);
        ReadingClubMember membership = requireMember(clubId, readerId);
        if (currentPage < 0 || currentPage > club.getTotalPages()) {
            throw new InvalidRequestException("A página precisa estar entre 0 e o total do livro.");
        }
        membership.updateProgress(currentPage, shareProgress);
        return viewFor(club, readerId);
    }

    @Transactional
    public ReadingClubView postMessage(
            UUID readerId, UUID clubId, int pageNumber, String content) {
        ReadingClub club = requireClub(clubId);
        ReadingClubMember membership = requireMember(clubId, readerId);
        String normalizedContent = normalize(content, "mensagem", 1000);
        if (pageNumber < 0 || pageNumber > club.getTotalPages()) {
            throw new InvalidRequestException("A página informada não pertence a este livro.");
        }
        if (pageNumber > membership.getCurrentPage()) {
            throw new InvalidRequestException("Atualize seu progresso até essa página para comentar.");
        }
        messageRepository.saveAndFlush(
                new ReadingClubMessage(club, readerAccountService.findById(readerId), pageNumber, normalizedContent));
        return viewFor(club, readerId);
    }

    @Transactional
    public void leave(UUID readerId, UUID clubId) {
        ReadingClub club = requireClub(clubId);
        if (club.getOwnerId().equals(readerId)) {
            throw new ConflictException("Quem criou o clube precisa encerrá-lo para sair.");
        }
        memberRepository.delete(requireMember(clubId, readerId));
    }

    @Transactional
    public void close(UUID readerId, UUID clubId) {
        ReadingClub club = requireClub(clubId);
        requireMember(clubId, readerId);
        if (!club.getOwnerId().equals(readerId)) {
            throw new ForbiddenException("Só quem criou o clube pode encerrá-lo.");
        }
        clubRepository.delete(club);
    }

    private ReadingClubView viewFor(UUID clubId, UUID readerId) {
        return viewFor(requireClub(clubId), readerId);
    }

    private ReadingClubView viewFor(ReadingClub club, UUID readerId) {
        ReadingClubMember membership = requireMember(club.getId(), readerId);
        List<ReadingClubView.Member> members = memberRepository
                .findAllByClub_IdOrderByJoinedAtAsc(club.getId())
                .stream()
                .map(member -> new ReadingClubView.Member(
                        member.getReaderName(),
                        member.isShareProgress() || member.getReaderId().equals(readerId)
                                ? member.getCurrentPage()
                                : null,
                        member.isShareProgress(),
                        member.getReaderId().equals(readerId)))
                .toList();
        List<ReadingClubMessage> visibleMessages = new ArrayList<>(messageRepository
                .findTop100ByClub_IdAndPageNumberLessThanEqualOrderByCreatedAtDesc(
                        club.getId(), membership.getCurrentPage()));
        Collections.reverse(visibleMessages);
        List<ReadingClubView.Message> messages = visibleMessages.stream()
                .map(message -> new ReadingClubView.Message(
                        message.getId(),
                        message.getAuthorName(),
                        message.getPageNumber(),
                        message.getContent(),
                        message.getCreatedAt()))
                .toList();
        return new ReadingClubView(
                club.getId(),
                club.getInviteCode(),
                club.getName(),
                club.getBookTitle(),
                club.getBookAuthor(),
                club.getTotalPages(),
                club.getFinishBy(),
                membership.getCurrentPage(),
                pagesPerWeek(membership.getCurrentPage(), club.getTotalPages(), club.getFinishBy()),
                club.getOwnerId().equals(readerId),
                members.size(),
                members,
                messages);
    }

    private ReadingClub requireClub(UUID clubId) {
        return clubRepository.findById(clubId)
                .orElseThrow(() -> new ResourceNotFoundException("Clube de leitura não encontrado."));
    }

    private ReadingClubMember requireMember(UUID clubId, UUID readerId) {
        return memberRepository.findByClub_IdAndReader_Id(clubId, readerId)
                .orElseThrow(() -> new ForbiddenException("Você precisa participar deste clube."));
    }

    private void requireClubCapacity(UUID readerId) {
        if (memberRepository.countByReader_Id(readerId) >= FREE_CLUB_LIMIT
                && !subscriptionAccessService.hasPlusAccess(readerId)) {
            throw new ForbiddenException(
                    "O plano gratuito permite participar de até 3 clubes. "
                            + "O Readva Plus libera novos clubes; seus clubes atuais continuam acessíveis.");
        }
    }

    private int pagesPerWeek(int currentPage, int totalPages, LocalDate finishBy) {
        int pagesRemaining = Math.max(0, totalPages - currentPage);
        if (pagesRemaining == 0) return 0;
        long daysRemaining = Math.max(1, ChronoUnit.DAYS.between(LocalDate.now(), finishBy));
        return (int) Math.ceil((double) pagesRemaining * 7 / daysRemaining);
    }

    private String generateInviteCode() {
        for (int attempt = 0; attempt < 5; attempt++) {
            StringBuilder code = new StringBuilder(8);
            for (int index = 0; index < 8; index++) {
                code.append(INVITE_CHARACTERS.charAt(RANDOM.nextInt(INVITE_CHARACTERS.length())));
            }
            if (!clubRepository.findByInviteCodeIgnoreCase(code.toString()).isPresent()) {
                return code.toString();
            }
        }
        throw new InvalidRequestException("Não foi possível gerar um convite agora. Tente novamente.");
    }

    private String normalize(String value, String field, int maxLength) {
        if (value == null) throw new InvalidRequestException("Informe " + field + ".");
        String normalized = value.trim().replaceAll("\\s+", " ");
        if (normalized.isEmpty() || normalized.length() > maxLength) {
            throw new InvalidRequestException("Revise o campo " + field + ".");
        }
        return normalized;
    }
}

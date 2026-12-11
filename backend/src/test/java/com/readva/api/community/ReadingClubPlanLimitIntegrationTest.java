package com.readva.api.community;

import static org.assertj.core.api.Assertions.assertThatThrownBy;

import com.readva.api.account.application.ReaderAccountService;
import com.readva.api.account.domain.ReaderAccount;
import com.readva.api.community.application.ReadingClubService;
import com.readva.api.community.application.ReadingClubView;
import com.readva.api.shared.domain.ForbiddenException;
import java.time.LocalDate;
import java.util.concurrent.atomic.AtomicInteger;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.transaction.annotation.Transactional;

@SpringBootTest
@ActiveProfiles("test")
@Transactional
class ReadingClubPlanLimitIntegrationTest {
    private static final AtomicInteger READER_SEQUENCE = new AtomicInteger();

    @Autowired private ReaderAccountService readerAccountService;
    @Autowired private ReadingClubService readingClubService;
    @Autowired private PasswordEncoder passwordEncoder;

    @Test
    void freeReaderCanCreateThreeClubsButCannotCreateOrJoinAFourth() {
        ReaderAccount reader = createReader("free-reader");
        createThreeClubs(reader);

        assertThatThrownBy(() -> createClub(reader, "Clube extra"))
                .isInstanceOf(ForbiddenException.class)
                .hasMessageContaining("até 3 clubes");

        for (int index = 0; index < 3; index++) {
            ReaderAccount host = createReader("host-" + index);
            createClub(host, "Convite " + index);
        }
        ReaderAccount fourthHost = createReader("host-fourth");
        ReadingClubView fourthInvite = createClub(fourthHost, "Quarto convite");

        assertThatThrownBy(() -> readingClubService.join(reader.getId(), fourthInvite.inviteCode()))
                .isInstanceOf(ForbiddenException.class)
                .hasMessageContaining("até 3 clubes");
    }

    private void createThreeClubs(ReaderAccount reader) {
        for (int index = 0; index < 3; index++) {
            createClub(reader, "Clube " + index);
        }
    }

    private ReadingClubView createClub(ReaderAccount owner, String name) {
        return readingClubService.create(
                owner.getId(),
                name,
                "O livro de " + name,
                "Autora",
                200,
                LocalDate.now().plusDays(30));
    }

    private ReaderAccount createReader(String prefix) {
        int sequence = READER_SEQUENCE.incrementAndGet();
        return readerAccountService.create(
                prefix + sequence,
                prefix + sequence + "@example.com",
                passwordEncoder.encode("Leitura@123"));
    }
}

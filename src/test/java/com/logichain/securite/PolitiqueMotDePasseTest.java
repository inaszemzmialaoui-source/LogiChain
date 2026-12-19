package com.logichain.securite;

import com.logichain.common.ValidationException;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;

class PolitiqueMotDePasseTest {

    @Test
    void motDePasseValide() { PolitiqueMotDePasse.valider("Abcdef12"); }

    @Test
    void refuseTropCourtSansLettreSansChiffreOuNull() {
        assertThrows(ValidationException.class, () -> PolitiqueMotDePasse.valider("Ab1"));
        assertThrows(ValidationException.class, () -> PolitiqueMotDePasse.valider("abcdefgh"));
        assertThrows(ValidationException.class, () -> PolitiqueMotDePasse.valider("12345678"));
        assertThrows(ValidationException.class, () -> PolitiqueMotDePasse.valider(null));
        assertThrows(ValidationException.class, () -> PolitiqueMotDePasse.valider("a1".repeat(70)));
    }
}

package com.logichain.securite;

import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;

class CheminsTest {

    @Test
    void normalisation() {
        assertEquals("/", Chemins.normaliser(null));
        assertEquals("/", Chemins.normaliser(""));
        assertEquals("/admin/acteurs", Chemins.normaliser("/Admin//acteurs/"));
        assertEquals("/admin", Chemins.normaliser("/lots/../admin"));
        assertEquals("/", Chemins.normaliser("/.."));
    }
}

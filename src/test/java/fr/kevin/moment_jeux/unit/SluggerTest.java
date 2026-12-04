package fr.kevin.moment_jeux.unit;

import fr.kevin.moment_jeux.utils.Slugger;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;

class SluggerTest {
    private final Slugger slugger = new Slugger();

    @Test
    void normalizesCaseAccentsAndWhitespace() {
        assertEquals("pokemon--ecarlate", slugger.slugify("Pokémon : Écarlate"));
        assertEquals("hello-world", slugger.slugify("Hello\tWorld"));
    }

    @Test
    void preservesHyphensAndUnderscoresAndRemovesOtherSymbols() {
        assertEquals("jeu-2_beta", slugger.slugify("Jeu-2_Beta!"));
        assertEquals("", slugger.slugify("!?"));
        assertEquals("", slugger.slugify(""));
    }

    @Test
    void rejectsNullInput() {
        assertThrows(NullPointerException.class, () -> slugger.slugify(null));
    }
}

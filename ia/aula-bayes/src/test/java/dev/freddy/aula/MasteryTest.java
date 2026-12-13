package dev.freddy.aula;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;
import static org.junit.jupiter.api.Assertions.*;
import java.nio.file.Path;
import java.util.List;

class MasteryTest {
    @Test void evidenceUpdates() {
        var m = Mastery.DEFAULT;
        assertTrue(m.update(.25,true) > .25);
        assertTrue(m.update(.25,false) < .25);
        assertEquals(.475,m.probability(.25),1e-10);
    }

    @Test void brierUsesPreviousState() {
        assertEquals(.525*.525,Mastery.brier(List.of(new Mastery.Attempt("a",true))),1e-10);
    }

    @Test void revisitWeakTopic() {
        var rows = List.of(new Mastery.Attempt("a",true),new Mastery.Attempt("b",false));
        assertEquals("b",Mastery.choose(Mastery.replay(List.of("a","b"),rows),rows));
    }

    @Test void avoidRepeatedFailureLoop() {
        var fail = new Mastery.Attempt("b",false);
        var rows = List.of(new Mastery.Attempt("a",true),fail,fail);
        assertEquals("a",Mastery.choose(Mastery.replay(List.of("a","b"),rows),rows));
    }

    @Test void persistedHistoryAndUndo(@TempDir Path dir) throws Exception {
        String url = "jdbc:h2:file:"+dir.resolve("test").toAbsolutePath();
        try (var db = new PracticeDao(url)) { db.add("a",true); db.add("b",false); }
        try (var db = new PracticeDao(url)) {
            assertTrue(db.undo());
            assertEquals(List.of(new Mastery.Attempt("a",true)),db.history());
            assertTrue(db.undo());
            assertFalse(db.undo());
        }
    }

    @Test void quizHasThreeQuestionsPerSkill() throws Exception {
        var bank = Aula.questions();
        assertEquals(9,bank.size());
        for (var question : bank) {
            assertTrue(question.key()>=0 && question.key()<3);
            assertEquals(3,bank.stream().filter(q -> q.skill().equals(question.skill())).count());
        }
    }
}

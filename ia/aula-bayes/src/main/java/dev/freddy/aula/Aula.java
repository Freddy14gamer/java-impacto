package dev.freddy.aula;

import java.awt.*;
import java.io.*;
import java.nio.charset.StandardCharsets;
import java.sql.SQLException;
import java.util.List;
import javax.swing.*;

public class Aula {
    record Question(String skill,String text,List<String> options,int key,String explanation) {}
    private final List<Question> bank;
    private final PracticeDao dao;
    private final JFrame window = new JFrame("Aula Bayes · SQL");
    private final JLabel topic = new JLabel();
    private final JTextArea prompt = new JTextArea();
    private final JTextArea feedback = new JTextArea();
    private final JPanel answers = new JPanel(new GridLayout(3,1,0,7));
    private final JPanel scores = new JPanel(new GridLayout(1,3,10,0));
    private final JButton undo = new JButton("Deshacer último intento");

    static List<Question> questions() throws IOException {
        try (var stream = Aula.class.getResourceAsStream("/questions.tsv");
             var reader = new BufferedReader(new InputStreamReader(stream,StandardCharsets.UTF_8))) {
            return reader.lines().map(row -> {
                var f = row.split("\t",-1);
                return new Question(f[0],f[1],List.of(f[2],f[3],f[4]),Integer.parseInt(f[5]),f[6]);
            }).toList();
        }
    }

    Aula(PracticeDao dao,List<Question> bank) { this.dao=dao; this.bank=bank; }

    private void show() throws SQLException {
        var main = new JPanel();
        main.setLayout(new BoxLayout(main,BoxLayout.Y_AXIS));
        main.setBorder(BorderFactory.createEmptyBorder(22,26,22,26));
        for (var area : List.of(prompt,feedback)) {
            area.setLineWrap(true);
            area.setWrapStyleWord(true);
            area.setEditable(false);
            area.setOpaque(false);
            area.setRows(3);
        }
        prompt.setFont(new Font(Font.SANS_SERIF,Font.BOLD,19));
        feedback.setFont(new Font(Font.SANS_SERIF,Font.PLAIN,15));
        feedback.setText("Los porcentajes son estimaciones del modelo. Puedes deshacer tu última respuesta.");
        undo.addActionListener(event -> {
            try { dao.undo(); refresh(); feedback.setText("Intento retirado. Estimaciones recalculadas."); }
            catch (SQLException ex) { feedback.setText(ex.getMessage()); }
        });
        for (var component : new JComponent[]{scores,topic,prompt,answers,feedback,undo}) {
            component.setAlignmentX(Component.LEFT_ALIGNMENT);
            main.add(component);
            main.add(Box.createVerticalStrut(12));
        }
        window.setContentPane(main);
        window.setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        window.addWindowListener(new java.awt.event.WindowAdapter() {
            public void windowClosing(java.awt.event.WindowEvent e) {
                try { dao.close(); } catch (SQLException ex) { System.err.println(ex.getMessage()); }
            }
        });
        window.setSize(690,510);
        window.setLocationRelativeTo(null);
        refresh();
        window.setVisible(true);
    }

    private void refresh() throws SQLException {
        var history = dao.history();
        var skills = bank.stream().map(Question::skill).distinct().toList();
        var state = Mastery.replay(skills,history);
        var next = Mastery.choose(state,history);
        var options = bank.stream().filter(q -> q.skill.equals(next)).toList();
        var question = options.get(state.get(next).attempts() % options.size());
        scores.removeAll();
        state.forEach((name,p) -> {
            var bar = new JProgressBar(0,100);
            bar.setValue((int)Math.round(p.known()*100));
            bar.setStringPainted(true);
            bar.setString(name+" · "+bar.getValue()+"%");
            scores.add(bar);
        });
        undo.setEnabled(!history.isEmpty());
        topic.setText("Pregunta " + (history.size()+1) + "   /   " + next);
        prompt.setText(question.text);
        answers.removeAll();
        for (int i=0;i<3;i++) {
            boolean correct = question.key==i;
            var button = new JButton(question.options.get(i));
            button.addActionListener(event -> {
                try {
                    dao.add(next,correct);
                    feedback.setText((correct ? "Correcto. " : "Revisa la respuesta. ") + question.explanation);
                    refresh();
                } catch (SQLException ex) { feedback.setText(ex.getMessage()); }
            });
            answers.add(button);
        }
        window.revalidate();
        window.repaint();
    }

    public static void main(String[] args) throws Exception {
        if (args.length == 1 && args[0].equals("--demo")) {
            try (var db = new PracticeDao("jdbc:h2:mem:demo")) {
                db.add("filtros",true);
                db.add("grupos",false);
                db.add("uniones",true);
                var history = db.history();
                var state = Mastery.replay(List.of("filtros","grupos","uniones"),history);
                state.forEach((name,p) -> System.out.printf("%s %.1f%%%n",name,p.known()*100));
                System.out.println("Siguiente: "+Mastery.choose(state,history));
                System.out.printf("Brier: %.4f%n",Mastery.brier(history));
            }
            return;
        }
        var questions = questions();
        var db = new PracticeDao("jdbc:h2:file:./data/practica");
        SwingUtilities.invokeLater(() -> {
            try { new Aula(db,questions).show(); }
            catch (SQLException e) { JOptionPane.showMessageDialog(null,e.getMessage()); }
        });
    }
}

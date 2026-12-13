import java.awt.*;
import java.io.*;
import java.nio.charset.StandardCharsets;
import java.nio.file.*;
import java.util.concurrent.TimeUnit;
import javax.swing.*;
import javax.swing.border.EmptyBorder;

/** Cliente de escritorio. Cada herramienta se ejecuta en su propia JVM. */
public class Panel {
    record Tool(String folder, String title, String purpose) {
        public String toString() { return title; }
        Path example() { return Path.of(folder, "ejemplo.txt").toAbsolutePath(); }
    }

    static final Tool[] TOOLS = {
        new Tool("agua-nocturna", "Agua nocturna", "Detecta noches con consumo sostenido cuando una vivienda o local debería estar cerrado. Ayuda a decidir qué lecturas revisar antes de llamar a mantenimiento."),
        new Tool("despensa-fefo", "Despensa FEFO", "Sugiere qué lotes de un mismo artículo entregar primero en un comedor comunitario para evitar que los más antiguos queden olvidados."),
        new Tool("subtitulos", "Lectura de subtítulos", "Revisa archivos SRT de clases o tutoriales antes de publicarlos. Señala bloques superpuestos, duraciones inválidas y texto que pasa demasiado rápido."),
        new Tool("respaldo", "Verifica tu respaldo", "Encuentra documentos que faltan o cambiaron al copiar una carpeta, incluso cuando pesan lo mismo. El reporte distingue archivos extra y omite enlaces simbólicos."),
        new Tool("gastos-grupo", "Gastos compartidos", "Convierte aportes desiguales de un viaje en transferencias concretas. Reparte cada céntimo de una cuenta común y deja visible quién asume el redondeo."),
        new Tool("horario-estudio", "Horario compatible", "Elige una sección por curso evitando cruces con el trabajo. Si el horario es imposible, identifica un conjunto mínimo por inclusión de compromisos incompatibles para negociar un cambio."),
        new Tool("trueque-libros", "Trueque de libros", "Encuentra cadenas cerradas de intercambio entre estudiantes. Permite conseguir el libro buscado incluso si nadie acepta un intercambio directo."),
        new Tool("energia", "Consumo por horario", "Busca la franja de menor costo para un proceso que no se puede interrumpir y compara la elección con el horario actual. Se puede bloquear una hora de mantenimiento."),
        new Tool("fondo-vecinal", "Fondo vecinal", "Compara dos maneras de asignar un fondo común. Calcula la combinación con mayor puntuación y cuánto cambia al exigir representación de todas las zonas presentes."),
        new Tool("fusion-offline", "Fusión sin conexión", "Compara dos versiones de una ficha de campo con su original. Combina cambios independientes y detecta cuando dos ediciones aparentemente compatibles producen un intervalo de fechas imposible.")
    };

    private final JFrame frame = new JFrame("Impacto · Herramientas locales");
    private final JList<Tool> list = new JList<>(TOOLS);
    private final JTextArea input = new JTextArea();
    private final JTextArea output = new JTextArea();
    private final JTextArea description = new JTextArea();
    private final JLabel heading = new JLabel();
    private final JLabel status = new JLabel();
    private final JButton run = new JButton("Ejecutar");
    private final JButton open = new JButton("Abrir archivo…");
    private final JButton example = new JButton("Cargar ejemplo");
    private final JButton guide = new JButton("Ver guía");
    private Path source;
    private static final Color INK = new Color(25, 51, 57);
    private static final Color GREEN = new Color(184, 239, 181);

    private JPanel block(String name, JTextArea area) {
        var container = new JPanel(new BorderLayout(0,8));
        container.add(new JLabel(name),BorderLayout.NORTH);
        area.setFont(new Font(Font.MONOSPACED, Font.PLAIN, 14));
        area.setMargin(new Insets(12,12,12,12));
        area.setForeground(INK);
        container.add(new JScrollPane(area), BorderLayout.CENTER);
        return container;
    }

    void show() {
        var root = new JPanel(new BorderLayout(18,12));
        var left = new JPanel(new BorderLayout(0,18));
        left.setBackground(INK);
        left.setBorder(new EmptyBorder(22,14,18,14));
        var brand = new JLabel("  Impacto.");
        brand.setForeground(GREEN);
        brand.setFont(new Font(Font.SANS_SERIF,Font.BOLD,26));
        left.add(brand, BorderLayout.NORTH);
        list.setFont(new Font(Font.SANS_SERIF,Font.PLAIN,14));
        list.setBackground(INK);
        list.setForeground(Color.WHITE);
        list.setSelectionBackground(GREEN);
        list.setSelectionForeground(INK);
        list.setFixedCellHeight(39);
        list.setSelectionMode(ListSelectionModel.SINGLE_SELECTION);
        left.add(list);
        var foot = new JLabel("  10 herramientas   /   Java 27");
        foot.setForeground(Color.WHITE);
        left.add(foot, BorderLayout.SOUTH);
        root.add(left,BorderLayout.WEST);

        var main = new JPanel(new BorderLayout(0,14));
        main.setBorder(new EmptyBorder(22,0,20,18));
        var top = new JPanel(new BorderLayout(0,10));
        heading.setFont(new Font(Font.SANS_SERIF,Font.BOLD,26));
        heading.setForeground(INK);
        top.add(heading, BorderLayout.NORTH);
        description.setLineWrap(true);
        description.setWrapStyleWord(true);
        description.setOpaque(false);
        description.setEditable(false);
        description.setRows(3);
        description.setFont(new Font(Font.SANS_SERIF,Font.PLAIN,14));
        top.add(description);
        var toolbar = new JPanel(new FlowLayout(FlowLayout.LEFT,4,0));
        for (JButton b : new JButton[]{open,example,guide,run}) toolbar.add(b);
        top.add(toolbar,BorderLayout.SOUTH);
        main.add(top,BorderLayout.NORTH);

        output.setEditable(false);
        output.setBackground(new Color(239,247,242));
        var body = new JPanel(new GridLayout(2,1,0,14));
        body.add(block("Entrada editable",input));
        body.add(block("Resultado",output));
        main.add(body);
        main.add(status,BorderLayout.SOUTH);
        root.add(main);
        example.addActionListener(e -> select());
        open.addActionListener(e -> {
            var chooser = new JFileChooser();
            if (chooser.showOpenDialog(frame) == JFileChooser.APPROVE_OPTION)
                read(chooser.getSelectedFile().toPath());
        });
        guide.addActionListener(e -> {
            try {
                var text = new JTextArea(Files.readString(Path.of(list.getSelectedValue().folder,"README.md")),24,68);
                text.setLineWrap(true);
                text.setWrapStyleWord(true);
                text.setEditable(false);
                text.setCaretPosition(0);
                JOptionPane.showMessageDialog(frame,new JScrollPane(text),"Guía de uso",JOptionPane.PLAIN_MESSAGE);
            } catch (IOException error) { status.setText(error.getMessage()); }
        });
        run.addActionListener(e -> execute());
        list.addListSelectionListener(e -> {
            if (!e.getValueIsAdjusting() && list.getSelectedIndex() >= 0) select();
        });
        list.setSelectedIndex(0);
        frame.setContentPane(root);
        frame.setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        frame.setSize(970,690);
        frame.setMinimumSize(new Dimension(805,575));
        frame.setLocationRelativeTo(null);
        frame.setVisible(true);
    }

    private void select() {
        Tool tool = list.getSelectedValue();
        heading.setText(tool.title);
        description.setText(tool.purpose);
        read(tool.example());
    }

    private void read(Path file) {
        try {
            if (Files.size(file) > 2_000_000) throw new IOException("Máximo 2 MB en el panel");
            input.setText(Files.readString(file));
            input.setCaretPosition(0);
            source = file.toAbsolutePath();
            output.setText("");
            status.setText(file.getFileName() + " · Cambios temporales. Las fuentes se conservan.");
        } catch (IOException e) {
            source = null;
            input.setText("");
            output.setText("");
            status.setText("Error al abrir el archivo. " + e.getMessage());
        }
    }

    static String calculate(Tool tool, Path source, String text) throws Exception {
        Path tmp = Files.createTempFile("impacto-", ".txt");
        Path result = Files.createTempFile("resultado-", ".txt");
        try {
            if (tool.folder.equals("respaldo")) {
                var rows = text.lines().toList();
                if (rows.size() != 2 || rows.stream().anyMatch(String::isBlank))
                    throw new IllegalArgumentException("Indica dos carpetas");
                text = source.resolveSibling(rows.getFirst()) + "\n" + source.resolveSibling(rows.getLast());
            }
            Files.writeString(tmp,text);
            var java = Path.of(System.getProperty("java.home"),"bin","java");
            var jar = Path.of(tool.folder,"target",tool.folder + ".jar");
            if (!Files.isRegularFile(jar)) throw new IOException("Ejecuta mvn verify antes de abrir el panel.");
            var job = new ProcessBuilder(java.toString(), "-jar", jar.toString(), tmp.toString())
                    .redirectErrorStream(true).redirectOutput(result.toFile()).start();
            if (!job.waitFor(90,TimeUnit.SECONDS)) {
                job.destroyForcibly().waitFor();
                throw new IOException("Tiempo agotado. Para archivos grandes utiliza la consola.");
            }
            try (var reader = Files.newInputStream(result)) {
                String log = new String(reader.readNBytes(200000),StandardCharsets.UTF_8);
                if (job.exitValue() != 0)
                    throw new IOException("Revisa el formato. " + log.lines().findFirst().orElse("Error de lectura"));
                return log + (Files.size(result) > 200000 ? "\nVista truncada. Usa la consola para ver todo." : "");
            }
        } finally {
            Files.deleteIfExists(tmp);
            Files.deleteIfExists(result);
        }
    }

    private void execute() {
        if (source == null || input.getText().isBlank()) { status.setText("Faltan datos de entrada."); return; }
        var tool = list.getSelectedValue();
        var text = input.getText();
        var original = source;
        for (var c : new JComponent[]{run,open,example,list,input}) c.setEnabled(false);
        status.setText("Procesando…");
        new SwingWorker<String,Void>() {
            protected String doInBackground() throws Exception { return calculate(tool,original,text); }
            protected void done() {
                try {
                    output.setText(get());
                    output.setCaretPosition(0);
                    status.setText("Listo · Puedes copiar el resultado o cambiar los datos de entrada.");
                } catch (Exception ex) {
                    output.setText(ex.getCause() == null ? ex.toString() : ex.getCause().getMessage());
                    status.setText("No se pudo calcular el resultado.");
                } finally {
                    for (var c : new JComponent[]{run,open,example,list,input}) c.setEnabled(true);
                }
            }
        }.execute();
    }

    public static void main(String[] args) throws Exception {
        if (args.length == 1 && args[0].equals("--verify")) {
            for (var tool : TOOLS) {
                String answer = calculate(tool,tool.example(),Files.readString(tool.example()));
                if (answer.isBlank()) throw new AssertionError(tool.title);
                System.out.println(tool + "\n" + answer);
            }
        } else SwingUtilities.invokeLater(() -> new Panel().show());
    }
}

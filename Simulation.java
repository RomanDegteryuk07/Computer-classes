import javax.swing.*;
import javax.swing.border.*;
import java.awt.*;
import java.util.*;
import java.util.List;
import java.util.Timer;
import java.util.TimerTask;

public class Simulation extends JFrame {
    private JTextArea logArea;
    private JTextArea classAArea, classBArea;
    private JLabel stepLabel;
    private JButton startBtn, stopBtn, stepBtn, resetBtn;
    private Timer timer;
    private int step = 0;
    private boolean running = false;

    private Random rand = new Random();
    private List<Classroom> classrooms;
    private List<User> users;
    private List<Computer> allComputers;

    public Simulation() {
        setTitle("🖥️ Симуляция компьютерных классов");
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setSize(900, 700);
        setLocationRelativeTo(null);
        setLayout(new BorderLayout(10, 10));

        initComponents();
        initSimulation();

        setVisible(true);
    }

    private void initComponents() {
        JPanel controlPanel = new JPanel(new FlowLayout(FlowLayout.CENTER, 10, 10));
        controlPanel.setBorder(new TitledBorder("Управление"));
        // Панель управления
        startBtn = new JButton("▶ Запустить");
        stopBtn = new JButton("⏹ Остановить");
        stepBtn = new JButton("⏩ Шаг");
        resetBtn = new JButton("🔄 Сброс");
        stepLabel = new JLabel("Шаг: 0");
        stepLabel.setFont(new Font("Times New Roman", Font.BOLD, 14));

        controlPanel.add(startBtn);
        controlPanel.add(stopBtn);
        controlPanel.add(stepBtn);
        controlPanel.add(resetBtn);
        controlPanel.add(stepLabel);

        JPanel classesPanel = new JPanel(new GridLayout(1, 2, 10, 10));
        classesPanel.setBorder(new TitledBorder("Компьютерные классы"));
        // Панель компьютерных классов
        classAArea = new JTextArea();
        classAArea.setEditable(false);
        classAArea.setFont(new Font("Monospaced", Font.PLAIN, 12));
        classBArea = new JTextArea();
        classBArea.setEditable(false);
        classBArea.setFont(new Font("Monospaced", Font.PLAIN, 12));

        classesPanel.add(createClassPanel("Класс A", classAArea));
        classesPanel.add(createClassPanel("Класс B", classBArea));
        // Журнал событий
        logArea = new JTextArea();
        logArea.setEditable(false);
        logArea.setFont(new Font("Monospaced", Font.PLAIN, 11));
        JScrollPane logScroll = new JScrollPane(logArea);
        logScroll.setBorder(new TitledBorder("Журнал событий"));
        logScroll.setPreferredSize(new Dimension(850, 200));

        add(controlPanel, BorderLayout.NORTH);
        add(classesPanel, BorderLayout.CENTER);
        add(logScroll, BorderLayout.SOUTH);

        startBtn.addActionListener(e -> startSimulation());
        stopBtn.addActionListener(e -> stopSimulation());
        stepBtn.addActionListener(e -> performStep());
        resetBtn.addActionListener(e -> resetSimulation());
    }

    private JPanel createClassPanel(String title, JTextArea area) {
        JPanel panel = new JPanel(new BorderLayout());
        panel.setBorder(new TitledBorder(title));
        JScrollPane scroll = new JScrollPane(area);
        scroll.setPreferredSize(new Dimension(400, 300));
        panel.add(scroll, BorderLayout.CENTER);
        return panel;
    }

    private void log(String msg) {
        SwingUtilities.invokeLater(() -> logArea.append(msg + "\n"));
    }

    private void updateUI() {
        StringBuilder sbA = new StringBuilder();
        StringBuilder sbB = new StringBuilder();

        for (Computer c : allComputers) {
            if (c instanceof WorkStation) {
                WorkStation ws = (WorkStation) c;
                String status = "";
                if (ws.isFree() && !ws.broken) status = "✅ Свободна";
                else if (!ws.isFree() && !ws.broken) status = "❎ Занята";
                else if (ws.broken) status = "☠ Сломана";

                String line = ws.getMaxResolution() + "px - " + status + "\n";
                if (ws.getClassroomId().equals("A")) sbA.append(line);
                else sbB.append(line);
            }
        }

        classAArea.setText(sbA.toString());
        classBArea.setText(sbB.toString());
        stepLabel.setText("Шаг: " + step);
    }

    private void initSimulation() {
        Classroom classA = new Classroom("A", true);
        Classroom classB = new Classroom("B", true);
        classrooms = Arrays.asList(classA, classB);

        Server srv1 = new Server("Xeon", 64, 1024, 0.02, false, 0, true, false, false);
        Server srv2 = new Server("EPYC", 32, 512, 0.03, false, 0, false, true, true);
        srv1.addClassroom("A");
        srv2.addClassroom("B");
        classA.addServer(srv1);
        classB.addServer(srv2);

        for (int i = 0; i < 10; i++) {
            classA.addWorkstation(new WorkStation("i5", 16, 512, 0.05, false, 0, 1920, "A"));
        }
        for (int i = 0; i < 8; i++) {
            classB.addWorkstation(new WorkStation("Ryzen", 16, 512, 0.05, false, 0, 1080, "B"));
        }

        users = new ArrayList<>();
        users.add(new User(8080, "192.168.1.10", 1920, true, false));
        users.add(new User(8081, "192.168.1.11", 1080, false, true));
        users.add(new User(8082, "192.168.1.12", 1920, true, true));

        allComputers = new ArrayList<>();
        for (Classroom c : classrooms) {
            allComputers.addAll(c.getWorkstations());
            allComputers.addAll(c.getServers());
        }

        step = 0;
        updateUI();
        log("✅ Симуляция инициализирована");
    }

    private void performStep() {
        step++;
        log("\n ШАГ " + step + "");

        for (Computer c : allComputers) {
            c.computerCrash();
        }

        if (rand.nextDouble() < 0.3 && users.size() < 25) {
            int newRes = rand.nextBoolean() ? 1080 : 1920;
            boolean newDB = rand.nextBoolean();
            boolean newGIS = rand.nextBoolean();
            users.add(new User(9000 + rand.nextInt(1000), "10.0.0." + rand.nextInt(255), newRes, newDB, newGIS));
            log("👤 Появился новый пользователь");
        }

        for (User u : users) {
            if (u.isOnline()) {
                if (rand.nextDouble() < 0.2) {
                    u.logout();
                    log("🚪 Пользователь " + u + " вышел");
                }
            } else {
                boolean entered = false;
                for (int attempt = 0; attempt < 3 && !entered; attempt++) {
                    Classroom target = classrooms.get(rand.nextInt(classrooms.size()));
                    WorkStation ws = target.findFreeWorkstation(u.getNeedResolution());
                    if (ws != null && !ws.broken) {
                        ws.occupy();
                        u.enter();
                        u.setClassroomId(target.getId());
                        entered = true;
                        log("🚪 Пользователь " + u + " вошёл в класс " + target.getId());
                    }
                }
                if (!entered) log("❌ Пользователь " + u + " не нашёл станцию");
            }
        }

        if (rand.nextDouble() < 0.1 && classrooms.size() >= 2) {
            Classroom from = classrooms.get(rand.nextInt(classrooms.size()));
            if (!from.getWorkstations().isEmpty()) {
                WorkStation ws = from.getWorkstations().get(rand.nextInt(from.getWorkstations().size()));
                Classroom to = classrooms.get(rand.nextInt(classrooms.size()));
                if (to != from) {
                    from.getWorkstations().remove(ws);
                    to.addWorkstation(ws);
                    log("🔄 Станция перемещена из " + from.getId() + " в " + to.getId());
                }
            }
        }

        updateUI();
    }

    private void startSimulation() {
        if (running) return;
        running = true;
        timer = new Timer();
        timer.schedule(new TimerTask() {
            @Override
            public void run() {
                if (running) SwingUtilities.invokeLater(() -> performStep());
            }
        }, 0, 1000);
        log("▶ Симуляция запущена");
    }

    private void stopSimulation() {
        if (timer != null) timer.cancel();
        running = false;
        log("⏹ Симуляция остановлена");
    }

    private void resetSimulation() {
        stopSimulation();
        initSimulation();
        log("🔄 Симуляция сброшена");
        updateUI();
    }

    public static void main(String[] args) {
        SwingUtilities.invokeLater(Simulation::new);
    }
}
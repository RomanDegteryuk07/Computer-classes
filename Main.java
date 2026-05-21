import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;
import java.util.Random;

public class Main {
    public static void main(String[] args) {
        Random rand = new Random();

        Classroom classA = new Classroom("A", true);
        Classroom classB = new Classroom("B", true);
        List<Classroom> classrooms = Arrays.asList(classA, classB);

        Server serverDB = new Server("Xeon", 64, 1024, 0.02, false, 0, true, false, false);
        Server serverGIS = new Server("EPYC", 32, 512, 0.03, false, 0, false, true, true);
        Server serverBoth = new Server("Intel", 128, 2048, 0.01, false, 0, true, true, true);

        serverDB.addClassroom("A");
        serverGIS.addClassroom("B");
        serverBoth.addClassroom("A");
        serverBoth.addClassroom("B");

        classA.addServer(serverDB);
        classA.addServer(serverBoth);
        classB.addServer(serverGIS);
        classB.addServer(serverBoth);

        for (int i = 0; i < 10; i++) {
            classA.addWorkstation(new WorkStation("i5", 16, 512, 0.05, false, 0, 1920, "A"));
        }
        for (int i = 0; i < 8; i++) {
            classB.addWorkstation(new WorkStation("Ryzen", 16, 512, 0.05, false, 0, 1080, "B"));
        }

        List<User> users = new ArrayList<>();
        users.add(new User(8080, "192.168.1.10", 1920, true, false));
        users.add(new User(8081, "192.168.1.11", 1080, false, true));
        users.add(new User(8082, "192.168.1.12", 1920, true, true));

        List<Computer> allComputers = new ArrayList<>();
        for (Classroom c : classrooms) {
            allComputers.addAll(c.getWorkstations());
            allComputers.addAll(c.getServers());
        }

        for (int step = 1; step <= 10; step++) {
            System.out.println("\n" + "ШАГ " + step + "\n");

            for (Computer comp : allComputers) {
                comp.computerCrash();
            }

            if (rand.nextDouble() < 0.3 && users.size() < 25) {
                int newRes = rand.nextBoolean() ? 1080 : 1920;
                boolean newDB = rand.nextBoolean();
                boolean newGIS = rand.nextBoolean();
                users.add(new User(9000 + rand.nextInt(1000), "10.0.0." + rand.nextInt(255), newRes, newDB, newGIS));
                System.out.println("[СОБЫТИЕ] Появился новый пользователь");
            }

            for (User u : users) {
                if (u.isOnline()) {
                    if (rand.nextDouble() < 0.2) {
                        u.logout();
                        System.out.println("[ВЫХОД] " + u.getId() + " вышел из сети");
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
                            System.out.println("[ВХОД] Пользователь " + u.getId() + " в класс " + target.getId() + " на станцию с разрешением " + ws.getMaxResolution());
                        }
                    }
                    if (!entered) {
                        System.out.println("[ОТКАЗ] Пользователь " + u.getId() + " не нашёл свободную станцию (3 попытки)");
                    }
                }
            }
            if (rand.nextDouble() < 0.1) {
                for (Classroom c : classrooms) {
                    List<WorkStation> wsList = c.getWorkstations();
                    if (!wsList.isEmpty()) {
                        WorkStation randomWS = wsList.get(rand.nextInt(wsList.size()));
                        Classroom other = classrooms.get(rand.nextInt(classrooms.size()));
                        if (other != c) {
                            c.getWorkstations().remove(randomWS);
                            other.addWorkstation(randomWS);
                            System.out.println("[ПЕРЕМЕЩЕНИЕ] Станция перемещена из " + c.getId() + " в " + other.getId());
                            break;
                        }
                    }
                }
            }
        }
        long totalWS = 0;
        for (Computer c : allComputers) {
            if (c instanceof WorkStation) totalWS++;
        }
        System.out.println("Рабочих станций всего: " + totalWS);

        long ws1920 = 0;
        for (Computer c : allComputers) {
            if (c instanceof WorkStation) {
                WorkStation ws = (WorkStation) c;
                if (ws.getMaxResolution() >= 1920) ws1920++;
            }
        }
        System.out.println("из них с разрешением ≥ 1920: " + ws1920);

        long totalServers = 0;
        for (Computer c : allComputers) {
            if (c instanceof Server) totalServers++;
        }
        System.out.println("Серверов всего: " + totalServers);

        long dbServers = 0;
        for (Computer c : allComputers) {
            if (c instanceof Server) {
                Server s = (Server) c;
                if (s.hasDB()) dbServers++;
            }
        }
        System.out.println("с СУБД: " + dbServers);

        long gisServers = 0;
        for (Computer c : allComputers) {
            if (c instanceof Server) {
                Server s = (Server) c;
                if (s.hasGIS()) gisServers++;
            }
        }
        System.out.println("с ГИС: " + gisServers);

        long freeWS = 0;
        for (Computer c : allComputers) {
            if (c instanceof WorkStation) {
                WorkStation ws = (WorkStation) c;
                if (!ws.broken && ws.isFree()) freeWS++;
            }
        }
        System.out.println("Свободных исправных станций: " + freeWS);

        long brokenTotal = 0;
        long brokenWS = 0;
        long brokenSrv = 0;
        for (Computer c : allComputers) {
            if (c.broken) {
                brokenTotal++;
                if (c instanceof WorkStation)
                    brokenWS++;
                if (c instanceof Server)
                    brokenSrv++;
            }
        }
        System.out.println("Неисправных компьютеров всего: " + brokenTotal);
        System.out.println("рабочих станций: " + brokenWS);
        System.out.println("серверов: " + brokenSrv);

        long backupServers = 0;
        for (Computer c : allComputers) {
            if (c instanceof Server) {
                Server s = (Server) c;
                if (s.hasBackup() && s.isBackupUsed()) backupServers++;
            }
        }
        System.out.println("Серверов с резервированием, переживших одиночный сбой: " + backupServers);
    }
}

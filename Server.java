import java.util.ArrayList;
import java.util.List;

public class Server extends Computer {
    private boolean hasDB;
    private boolean hasGIS;
    private boolean hasBackup;
    private boolean backupUsed;
    private List<String> classrooms;

    public Server(String processorType, int volumeRAM, int hardDiskCapacity, double probabilityOfFailuresWithinAnHour, boolean broken, int timeForRepairs, boolean hasDB, boolean hasGIS, boolean hasBackup) {
        super(processorType, volumeRAM, hardDiskCapacity, probabilityOfFailuresWithinAnHour, broken, timeForRepairs);
        this.hasDB = hasDB;
        this.hasGIS = hasGIS;
        this.hasBackup = hasBackup;
        this.backupUsed = false;
        this.classrooms = new ArrayList<>();
    }

    public void addClassroom(String classroomId) {
        classrooms.add(classroomId);
    }
    public List<String> getClassrooms() {
        return classrooms;
    }
    public boolean hasDB() {
        return hasDB;
    }
    public boolean hasGIS() {
        return hasGIS;
    }
    public boolean hasBackup() {
        return hasBackup;
    }
    public boolean isBackupUsed() {
        return backupUsed;
    }
    public void setBackupUsed(boolean used) {
        this.backupUsed = used;
    }
    public void checkAndHandleBackup() {
        if (!broken && hasBackup && !backupUsed && !classrooms.isEmpty()) {
            backupUsed = true;
            System.out.println("Сервер " + this + " пережил одиночный сбой.");
        }
    }

    @Override
    public void turnOn() {
        if (broken) {
            System.out.println("Сервер сломан! Включение невозможно.");
        } else {
            System.out.println("Сервер включён. Режим 24/7.");
            System.out.println("СУБД: " + (hasDB ? "есть" : "нет"));
            System.out.println("ГИС: " + (hasGIS ? "есть" : "нет"));
            System.out.println("Резервирование: " + (hasBackup ? "есть" : "нет"));
            System.out.println("Обслуживает классы: " + classrooms);
        }
    }

    @Override
    public void showSpecs() {
        super.showSpecs();
        System.out.println("СЕРВЕР:");
        System.out.println("СУБД: " + (hasDB ? "Да" : "Нет"));
        System.out.println("ГИС: " + (hasGIS ? "Да" : "Нет"));
        System.out.println("Резервирование: " + (hasBackup ? "Да" : "Нет"));
        System.out.println("Сбой резерва использован: " + (backupUsed ? "Да" : "Нет"));
        System.out.println("Обслуживает классы: " + classrooms);
    }

    @Override
    public String toString() {
        return "Server(DB=" + hasDB + ", GIS=" + hasGIS + ", Backup=" + hasBackup + ")";
    }
}
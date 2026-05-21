public class WorkStation extends Computer {
    private int maxResolution;
    private boolean free;
    private String classroomId;

    public WorkStation(String processorType, int volumeRAM, int hardDiskCapacity, double probabilityOfFailuresWithinAnHour, boolean broken, int timeForRepairs, int maxResolution, String classroomId) {
        super(processorType, volumeRAM, hardDiskCapacity, probabilityOfFailuresWithinAnHour, broken, timeForRepairs);
        this.maxResolution = maxResolution;
        this.free = true;
        this.classroomId = classroomId;
    }

    public boolean canServe(int needResolution){
        return !broken && free && maxResolution >= needResolution;
    }

    public void occupy() {
        free = false;
    }

    public void release() {
        free = true;
    }

    public boolean isFree() {
        return free;
    }

    public int getMaxResolution() {
        return maxResolution;
    }

    public String getClassroomId() {
        return classroomId;
    }

    @Override
    public void turnOn() {
        if (broken) {
            System.out.println("Рабочая станция сломана");
        } else {
            System.out.println("Рабочая станция включена. Разрешение: " + maxResolution);
        }
    }

    @Override
    public void showSpecs() {
        super.showSpecs();
        System.out.println("РАБОЧАЯ СТАНЦИЯ:");
        System.out.println("Макс. разрешение: " + maxResolution);
        System.out.println("Класс: " + classroomId);
        System.out.println("Свободна: " + (free ? "Да" : "Нет"));
    }

    @Override
    public String toString() {
        return "Workstation(" + maxResolution + "px, " + classroomId + ")";
    }
}
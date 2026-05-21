import java.util.Random;

public abstract class Computer{
    Random random = new Random();

    private String processorType;
    private int volumeRAM;
    private int hardDiskCapacity;
    private double probabilityOfFailuresWithinAnHour;
    public boolean broken;
    private int timeForRepairs;

    public Computer(String processorType, int volumeRAM, int hardDiskCapacity, double probabilityOfFailuresWithinAnHour, boolean broken, int timeForRepairs){
        this.processorType = processorType;
        this.volumeRAM = volumeRAM;
        this.hardDiskCapacity = hardDiskCapacity;
        this.probabilityOfFailuresWithinAnHour = probabilityOfFailuresWithinAnHour;
        this.broken = broken;
        this.timeForRepairs = timeForRepairs;
    }
    public String getProcessorType(){
        return processorType;
    }
    public void setProcessorType(String processorType){
        this.processorType = processorType;
    }
    public int getVolumeRAM(){
        return volumeRAM;
    }
    public void setVolumeRAM(int volumeRAM){
        this.volumeRAM = volumeRAM;
    }
    public int getHardDiskCapacity(){
        return hardDiskCapacity;
    }
    public void setHardDiskCapacity(int hardDiskCapacity){
        this.hardDiskCapacity = hardDiskCapacity;
    }
    public double getProbabilityOfFailuresWithinAnHour(){
        return probabilityOfFailuresWithinAnHour;
    }
    public void setProbabilityOfFailuresWithinAnHour(double probabilityOfFailuresWithinAnHour){
        this.probabilityOfFailuresWithinAnHour = probabilityOfFailuresWithinAnHour;
    }
    public boolean getBroken(){
        return broken;
    }
    public void setBroken(boolean broken){
        this.broken = broken;
    }
    public int getTimeForRepairs(){
        return timeForRepairs;
    }
    public void setTimeForRepairs(int timeForRepairs){
        this.timeForRepairs = timeForRepairs;
    }
    public void computerCrash() {
        double percent = random.nextDouble();
        if (percent < probabilityOfFailuresWithinAnHour) {
            if (this instanceof Server) {
                Server s = (Server) this;
                if (s.hasBackup() && !s.isBackupUsed()) {
                    s.setBackupUsed(true);
                    System.out.println("[РЕЗЕРВ] Сервер " + this + " пережил одиночный сбой");
                    return;
                }
            }

            broken = true;
            System.out.println("Компьютер сломан!");
        }
    }
    public abstract void turnOn();

    public void turnOff() {
        if (broken) {
            System.out.println("Компьютер сломан, выключить невозможно!");
        } else {
            System.out.println("Компьютер выключен");
        }
    }

    public void compute(int a, int b) {
        if (broken) {
            System.out.println("Компьютер сломан, вычисления невозможны!");
        } else {
            System.out.println(processorType + " вычисляет: " + a + " + " + b + " = " + (a + b));
        }
    }

    public void runProgram(String programName) {
        if (broken) {
            System.out.println("Компьютер сломан, программа не запустится!");
        } else {
            System.out.println("Запуск программы: " + programName);
            computerCrash();
        }
    }

    public void repair(int hours) {
        if (broken) {
            timeForRepairs += hours;
            System.out.println("Компьютер ремонтируется, Время ремонта: " + timeForRepairs + " часов");

            if (timeForRepairs >= 5) {
                broken = false;
                timeForRepairs = 0;
                System.out.println("Компьютер отремонтирован!");
            }
        } else {
            System.out.println("Компьютер не сломан, ремонт не требуется!");
        }
    }

    public void showSpecs() {
        System.out.println("КОМПЬЮТЕР:");
        System.out.println("Процессор: " + processorType);
        System.out.println("Оперативная память: " + volumeRAM + " ГБ");
        System.out.println("Жёсткий диск: " + hardDiskCapacity + " ГБ");
        System.out.println("Вероятность поломки за час: " + (probabilityOfFailuresWithinAnHour * 100) + "%");
        System.out.println("Состояние: " + (broken ? "Сломан" : "Исправлен"));
    }
}



public class User {
    private static int nextId = 1;

    private int id;
    private int port;
    private String address;
    private int needResolution;
    private boolean needDB;
    private boolean needGIS;
    private boolean online;
    private String classroomId;

    public User(int port, String address, int needResolution, boolean needDB, boolean needGIS) {
        this.id = nextId++;
        this.port = port;
        this.address = address;
        this.needResolution = needResolution;
        this.needDB = needDB;
        this.needGIS = needGIS;
        this.online = false;
        this.classroomId = null;
    }

    public int getId() {
        return id;
    }

    public int getPort() {
        return port;
    }

    public String getAddress() {
        return address;
    }

    public int getNeedResolution() {
        return needResolution;
    }

    public boolean needDB() {
        return needDB;
    }

    public boolean needGIS() {
        return needGIS;
    }

    public boolean isOnline() {
        return online;
    }

    public String getClassroomId() {
        return classroomId;
    }

    public void setOnline(boolean online) {
        this.online = online;
    }

    public void setClassroomId(String classroomId) {
        this.classroomId = classroomId;
    }

    public boolean enter(){
        if (online) {
            return false;
        }
        online = true;
        return true;
    }

    public void logout(){
        online = false;
        classroomId = null;
    }

    @Override
    public String toString() {
        return "User{" + "id=" + id + ", port=" + port + ", address='" + address + '\'' + ", needResolution=" + needResolution + ", needDB=" + needDB + ", needGIS=" + needGIS + ", online=" + online + (classroomId != null ? ", classroom='" + classroomId + '\'' : "") + '}';
    }
}

import java.util.ArrayList;
import java.util.List;

public class Classroom {
    private String id;
    private List<WorkStation> workstations;
    private List<Server> servers;
    private boolean hasInternet;

    public Classroom(String id, boolean hasInternet) {
        this.id = id;
        this.hasInternet = hasInternet;
        this.workstations = new ArrayList<>();
        this.servers = new ArrayList<>();
    }

    public void addWorkstation(WorkStation ws) {
        workstations.add(ws);
    }

    public void addServer(Server s) {
        servers.add(s);
    }

    public String getId() {
        return id;
    }

    public List<WorkStation> getWorkstations() {
        return workstations;
    }

    public List<Server> getServers() {
        return servers;
    }

    public boolean hasInternet() {
        return hasInternet;
    }

    public boolean isOperational() {
        return hasInternet || !servers.isEmpty();
    }

    public WorkStation findFreeWorkstation(int needResolution) {
        for (WorkStation ws : workstations) {
            if (ws.canServe(needResolution)) {
                return ws;
            }
        }
        return null;
    }

    public boolean hasDBServer() {
        for (Server s : servers) {
            if (s.hasDB() && !s.broken) {
                return true;
            }
        }
        return false;
    }

    public boolean hasGISServer() {
        for (Server s : servers) {
            if (s.hasGIS() && !s.broken) {
                return true;
            }
        }
        return false;
    }

    @Override
    public String toString() {
        return "Classroom{" + "id='" + id + '\'' + ", workstations=" + workstations.size() + ", servers=" + servers.size() + ", hasInternet=" + hasInternet + '}';
    }
}
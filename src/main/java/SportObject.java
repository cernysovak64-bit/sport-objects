import java.time.LocalDate;

public class SportObject {
    private final int id;
    private final String name;
    private final Region region;
    private final String address;
    private final LocalDate registryDate;

    public SportObject(int id, String name, Region region, String address, LocalDate registryDate) {
        this.id = id;
        this.name = name;
        this.region = region;
        this.address = address;
        this.registryDate = registryDate;
    }

    public int getId() {
        return id;
    }

    public String getName() {
        return name;
    }

    public Region getRegion() {
        return region;
    }

    public String getAddress() {
        return address;
    }

    public LocalDate getRegistryDate() {
        return registryDate;
    }

    @Override
    public String toString() {
        return id + " — " + name + " — " + region + " — " + address + " — " + registryDate;
    }
}

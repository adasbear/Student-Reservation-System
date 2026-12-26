package service;

import java.io.File;
import java.io.FileInputStream;
import java.io.FileOutputStream;
import java.io.ObjectInputStream;
import java.io.ObjectOutputStream;
import java.io.Serializable;

// Saves and loads all app data in one file using plain Java serialization.
// The file is stored in the folder where the app is started (the repo folder).
public class DataStore {
    public static final String FILE_NAME = "reservation-data.dat";

    private DataStore() {
    }

    // All data that is saved between runs
    public static class Data implements Serializable {
        private static final long serialVersionUID = 1L;
        public AuthService authService;
        public LabService labService;
        public ReservationService reservationService;
        public MaintenanceService maintenanceService;

        public Data(AuthService authService,
                    LabService labService,
                    ReservationService reservationService,
                    MaintenanceService maintenanceService) {
            this.authService = authService;
            this.labService = labService;
            this.reservationService = reservationService;
            this.maintenanceService = maintenanceService;
        }
    }

    public static File getFile() {
        return new File(System.getProperty("user.dir"), FILE_NAME);
    }

    // Save all data to the data file and to the database (if configured).
    // Returns true on success.
    public static boolean save(Data data) {
        if (data == null) {
            return false;
        }
        boolean fileOk;
        try (ObjectOutputStream out = new ObjectOutputStream(new FileOutputStream(getFile()))) {
            out.writeObject(data);
            fileOk = true;
        } catch (Exception e) {
            System.out.println("Could not save data: " + e.getMessage());
            fileOk = false;
        }
        boolean dbOk = true;
        if (SupabaseStore.isConfigured()) {
            dbOk = SupabaseStore.saveAll(data);
        }
        return fileOk && dbOk;
    }

    // Load data from the database if it is configured and reachable.
    // Otherwise load saved data from the local file.
    // Returns null if there is no data yet, so the app starts with the default data.
    public static Data load() {
        Data fromDb = SupabaseStore.loadData();
        if (fromDb != null) {
            return fromDb;
        }
        File file = getFile();
        if (!file.isFile()) {
            return null;
        }
        try (ObjectInputStream in = new ObjectInputStream(new FileInputStream(file))) {
            Object obj = in.readObject();
            if (obj instanceof Data) {
                return (Data) obj;
            }
            return null;
        } catch (Exception e) {
            System.out.println("Could not load saved data, starting with default data: " + e.getMessage());
            return null;
        }
    }

    // Save the data automatically when the app closes
    public static void installShutdownHook(final Data data) {
        Runtime.getRuntime().addShutdownHook(new Thread(() -> save(data)));
    }
}

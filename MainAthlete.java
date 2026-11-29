import java.util.ArrayList;

interface AthleteObserver {
    void update(String message);
}

class MedicalStaff implements AthleteObserver {

    public void update(String message) {
        System.out.println("MEDICAL ALERT: " + message);
    }
}

class BiometricSensor {

    private int heartRate;
    private double oxygen;

    public void update(int heartRate, double oxygen) {
        this.heartRate = heartRate;
        this.oxygen = oxygen;
    }

    public String getReadings() {
        return "Heart Rate: " + heartRate
                + " bpm, Oxygen: " + oxygen + "%";
    }
}

// Part 1
abstract class Athlete {

    protected String athleteId;
    protected String fullName;
    protected double fatigueIndex;

    private double hydration = 100;

    private BiometricSensor sensor = new BiometricSensor();

    private ArrayList<AthleteObserver> observers =
            new ArrayList<>();

    public Athlete(String id, String name) {
        athleteId = id;
        fullName = name;
        fatigueIndex = 0;
    }

    public abstract double calculateTrainingLoad(double duration);

    public abstract String getPerformanceReport();

    public void rest(double amount) {
        fatigueIndex = Math.max(0, fatigueIndex - amount);
    }

    public void updateHydration(double amount) {
        hydration = Math.max(0, Math.min(100, hydration + amount));
    }

    public void trackFatigue(double amount) {
        double oldFatigue = fatigueIndex;

        fatigueIndex = Math.min(100, fatigueIndex + amount);

        if (oldFatigue <= 85 && fatigueIndex > 85) {
            for (AthleteObserver observer : observers) {
                observer.update(fullName
                        + " has high fatigue: "
                        + fatigueIndex + "%");
            }
        }
    }

    public void addObserver(AthleteObserver observer) {
        observers.add(observer);
    }

    public void updateBiometrics(int heartRate, double oxygen) {
        sensor.update(heartRate, oxygen);
    }

    public String getBiometrics() {
        return sensor.getReadings();
    }

    public String getFullName() {
        return fullName;
    }

    public double getFatigueIndex() {
        return fatigueIndex;
    }

    public double getHydration() {
        return hydration;
    }
}

// Part 2 and 3
class EnduranceRunner extends Athlete {

    private double vo2Max;
    private double preferredPace;

    public EnduranceRunner(String id, String name,
                           double vo2Max, double pace) {
        super(id, name);
        this.vo2Max = vo2Max;
        this.preferredPace = pace;
    }

    public double calculateTrainingLoad(double duration) {
        return duration * Math.exp(0.003 * duration)
                * (vo2Max / 80);
    }

    public String getPerformanceReport() {
        return "Runner: " + fullName
                + "\nVO2 Max: " + vo2Max
                + "\nPreferred Pace: " + preferredPace
                + "\nFatigue: " + fatigueIndex + "%"
                + "\nHydration: " + getHydration() + "%"
                + "\n" + getBiometrics();
    }
}

class Weightlifter extends Athlete {

    private double oneRepMax;
    private double weightClass;

    private int sets;
    private int reps;
    private double weightUsed;

    public Weightlifter(String id, String name,
                        double oneRepMax, double weightClass) {
        super(id, name);
        this.oneRepMax = oneRepMax;
        this.weightClass = weightClass;
    }

    public void recordSession(int sets, int reps) {
        recordSession(sets, reps, oneRepMax * 0.7);
    }

    public void recordSession(int sets, int reps,
                              double weightUsed) {
        this.sets = sets;
        this.reps = reps;
        this.weightUsed = weightUsed;
    }

    public double calculateTrainingLoad(double duration) {
        return sets * reps * (weightUsed / oneRepMax)
                * (duration / 10);
    }

    public String getPerformanceReport() {
        return "Weightlifter: " + fullName
                + "\nOne Rep Max: " + oneRepMax + " kg"
                + "\nWeight Class: " + weightClass + " kg"
                + "\nSets: " + sets
                + "\nReps: " + reps
                + "\nWeight Used: " + weightUsed + " kg"
                + "\nFatigue: " + fatigueIndex + "%"
                + "\nHydration: " + getHydration() + "%"
                + "\n" + getBiometrics();
    }
}

// Part 4
class TrainingSquad {

    private String squadName;
    private ArrayList<Athlete> athletes = new ArrayList<>();

    public TrainingSquad(String name) {
        squadName = name;
    }

    public void addAthlete(Athlete athlete) {
        athletes.add(athlete);
    }

    public void removeAthlete(Athlete athlete) {
        athletes.remove(athlete);
    }

    public ArrayList<Athlete> getAthletes() {
        return athletes;
    }
}

// Part 5
class PerformanceAnalyticsHub {

    private static PerformanceAnalyticsHub instance =
            new PerformanceAnalyticsHub();

    private PerformanceAnalyticsHub() {
    }

    public static PerformanceAnalyticsHub getInstance() {
        return instance;
    }

    public void generateReport(ArrayList<Athlete> athletes) {

        System.out.println("\nFACILITY REPORT");

        for (Athlete athlete : athletes) {
            System.out.println(athlete.getFullName()
                    + " - Fatigue: "
                    + athlete.getFatigueIndex() + "%");
        }
    }
}

class AthleteFactory {

    public static Athlete createAthlete(
            String sport, String id, String name) {

        if (sport.equalsIgnoreCase("runner")) {
            return new EnduranceRunner(id, name, 65, 4.5);
        }

        if (sport.equalsIgnoreCase("weightlifter")) {
            return new Weightlifter(id, name, 180, 81);
        }

        return null;
    }
}

// Part 6
public class MainAthlete {

    public static void main(String[] args) {

        System.out.println("SPORTS PERFORMANCE SYSTEM");

        Athlete runner = AthleteFactory.createAthlete(
                "runner", "A001", "Alex");

        Athlete lifter = AthleteFactory.createAthlete(
                "weightlifter", "A002", "Jordan");

        System.out.println("\nAthletes created");

        MedicalStaff doctor = new MedicalStaff();

        runner.addObserver(doctor);
        lifter.addObserver(doctor);

        runner.updateBiometrics(150, 97);
        lifter.updateBiometrics(140, 98);

        Weightlifter weightlifter = (Weightlifter) lifter;

        weightlifter.recordSession(4, 8);
        weightlifter.recordSession(5, 5, 150);

        TrainingSquad squad =
                new TrainingSquad("Olympic Squad");

        squad.addAthlete(runner);
        squad.addAthlete(lifter);

        System.out.println("\nATHLETE REPORTS");

        for (Athlete athlete : squad.getAthletes()) {

            System.out.println("\n" + athlete.getPerformanceReport());

            System.out.println("Training Load: "
                    + athlete.calculateTrainingLoad(60));
        }

        System.out.println("\nFATIGUE TEST");

        runner.trackFatigue(90);
        lifter.trackFatigue(50);

        runner.rest(20);
        runner.updateHydration(-10);

        PerformanceAnalyticsHub hub1 =
                PerformanceAnalyticsHub.getInstance();

        PerformanceAnalyticsHub hub2 =
                PerformanceAnalyticsHub.getInstance();

        System.out.println("\nSINGLETON TEST: "
                + (hub1 == hub2));

        hub1.generateReport(squad.getAthletes());

        squad.removeAthlete(runner);

        System.out.println("\nAthletes remaining in squad: "
                + squad.getAthletes().size());

        System.out.println("Runner still exists: "
                + runner.getFullName());

        System.out.println("\nALL TESTS COMPLETED");
    }
}


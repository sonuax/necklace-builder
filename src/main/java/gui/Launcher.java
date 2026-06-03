package gui;

public class Launcher {
    public static boolean preventLaunchForTesting = false;

    public static void main(String[] args) {
        if (!preventLaunchForTesting) {
            MainApp.main(args);
        }
    }
}

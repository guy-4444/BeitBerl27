package lesson14.singleton;

public class MyApp {

    

    public void start() {
        System.out.println("App Opened");
        
        DB.init("MAIN");
        
        Screen splash = new Screen("Splash");
        Screen menu = new Screen("Menu");
        Screen game = new Screen("Game");
        Screen topTen = new Screen("Top Ten");
        Screen settings = new Screen("Settings");

        splash.open();
        menu.open();
        game.open();
        menu.open();
        game.open();
        menu.open();
        game.open();
        menu.open();
        topTen.open();
        menu.open();
        settings.open();
        settings.open();
        settings.open();

        DB.getInstance().print();

        System.out.println("App Closed");
    }



}

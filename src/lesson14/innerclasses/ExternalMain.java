package lesson14.innerclasses;

import lesson14.innerclasses.library.A;

public class ExternalMain {

    public void start() {
        A a = new A();
        a.f4();

        a.x.f5();
        a.x.i = 0;
    }

}

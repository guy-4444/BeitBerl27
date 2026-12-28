package lesson14.innerclasses.library;

public class A {

    private int y;
    public X x = new X();

    private void f1() {}
    void f2() {} // package-private
    protected void f3() {}
    public void f4() {}


    public class X extends A {
        public int i;
        public void f5() {}

        private void start() {
            A.this.f1();
            A.this.f2();
            A.this.f3();
            A.this.f4();
        }

        // Can't override but can see private function
        void f1() {
            y = 6;
            super.f1();
        }

        @Override
        void f2() {
            super.f2();
        }
    }
}

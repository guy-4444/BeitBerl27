package lesson11.smarthouse;

public class ScrollButton {

    public interface OnTouchListener {
        void onTouch();
        void onScroll(int value);
    }

    private String name;

    public ScrollButton(String name) {
        this.name = name;
    }

    private OnTouchListener onTouchListener;

    public void setOnTouchListener(OnTouchListener onTouchListener) {
        this.onTouchListener = onTouchListener;
    }

    public void touch() {
        System.out.println(name + " touched");
        if (onTouchListener != null) {
            onTouchListener.onTouch();
        }
    }

    public void scroll() {
        System.out.println(name + " scrolled");
        if (onTouchListener != null) {
            onTouchListener.onScroll(3);
        }
    }


}

package lesson11.smarthouse;

public class Button {

    public interface OnTouchListener {
        void onTouch();
    }

    private String name;

    public Button(String name) {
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
}

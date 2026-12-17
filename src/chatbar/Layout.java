package chatbar;

public record Layout(double position, boolean below) {
    public static final Layout DEFAULT = new Layout(0.48, false);

    public Layout {
        position = Double.isFinite(position) ? Math.clamp(position, 0, 1) : 0.48;
    }

    // Keep space on the selected side for at least one chat line.
    public int top(int height) {
        int min = below ? 2 : 24;
        return Math.clamp((int)Math.round(position * height) - 6, min,
                Math.max(min, height - (below ? 36 : 14)));
    }

    public Layout move(double top, int height) {
        Layout next = new Layout((top + 6) / height, below);
        return new Layout((next.top(height) + 6.0) / height, below);
    }

    public int lines(int height, int max, double step) {
        int room = below ? height - top(height) - 18 : top(height) - 6;
        return Math.max(1, Math.min(max, (int)(room / step)));
    }

    public int bottom(int height, int count, double step) {
        return below ? top(height) + 16 + (int)Math.ceil(count * step) : top(height) - 4;
    }
}

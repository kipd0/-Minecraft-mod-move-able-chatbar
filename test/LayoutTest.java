package chatbar;

public class LayoutTest {
    public static void main(String[] args) {
        assert Layout.DEFAULT.top(854) + 12 < 450;
        assert new Layout(Double.NaN, false).equals(Layout.DEFAULT);
        for (int h : new int[]{180, 240, 427, 480, 854, 1080}) {
            for (boolean below : new boolean[]{true, false}) {
                for (int y = -10; y <= h + 10; y++) {
                    Layout l = new Layout(.48, below).move(y, h);
                    int top = l.top(h);
                    assert top >= 2 && top + 12 < h;
                    if (y >= 24 && y <= h - 36) assert top == y;
                    for (double step : new double[]{4.5, 9, 13.5, 18}) {
                        int lines = l.lines(h, 20, step);
                        int bottom = l.bottom(h, lines, step);
                        assert lines > 0 && lines <= 20;
                        assert bottom <= h && bottom >= lines * step;
                        assert below ? bottom - lines * step >= top + 12 : bottom < top;
                    }
                }
            }
        }
        System.out.println("Layout tests passed");
    }
}

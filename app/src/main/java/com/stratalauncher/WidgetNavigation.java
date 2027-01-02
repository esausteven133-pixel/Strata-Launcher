package com.stratalauncher;

/** Navigation order for the three home screen widgets. */
final class WidgetNavigation {
    private WidgetNavigation() {}
    static int next(int current) {
        return current == 0 ? 1 : current == 1 ? 2 : 0;
    }
}

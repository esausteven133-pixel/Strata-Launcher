package com.stratalauncher;

public final class WidgetNavigationTest {
    public static void main(String[] args) {
        int page = 0;
        int[] expected = {1, 2, 0, 1, 2, 0};
        for (int next : expected) {
            page = WidgetNavigation.next(page);
            if (page != next) throw new AssertionError("Expected " + next + ", got " + page);
        }
        if (WidgetNavigation.next(-1) != 0 || WidgetNavigation.next(99) != 0)
            throw new AssertionError("Invalid page must return to WELCOME");
        System.out.println("Widget navigation tests passed");
    }
}

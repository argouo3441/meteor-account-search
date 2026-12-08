package com.argouo3441.accountsearch.mixin;

import meteordevelopment.meteorclient.gui.GuiTheme;
import meteordevelopment.meteorclient.gui.WindowScreen;
import meteordevelopment.meteorclient.gui.screens.accounts.AccountsScreen;
import meteordevelopment.meteorclient.gui.widgets.input.WTextBox;
import meteordevelopment.meteorclient.systems.accounts.Account;
import meteordevelopment.meteorclient.systems.accounts.Accounts;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.Redirect;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

import java.lang.reflect.Field;
import java.util.ArrayList;
import java.util.Iterator;
import java.util.List;
import java.util.Locale;

@Mixin(value = AccountsScreen.class, remap = false)
public abstract class AccountsScreenMixin extends WindowScreen {
    @Unique
    private static String accountSearch = "";

    @Unique
    private static int accountSearchCursor = -1;

    public AccountsScreenMixin(GuiTheme theme, String title) {
        super(theme, title);
    }

    @Unique
    private static int accountsearch$getCursor(WTextBox box) {
        try {
            Field f = WTextBox.class.getDeclaredField("cursor");
            f.setAccessible(true);
            return f.getInt(box);
        } catch (Exception e) {
            return -1;
        }
    }

    @Unique
    private static void accountsearch$setCursor(WTextBox box, int pos) {
        try {
            Field f = WTextBox.class.getDeclaredField("cursor");
            f.setAccessible(true);
            f.setInt(box, pos);
        } catch (Exception e) {
            box.setCursorMax();
        }
    }

    @Inject(method = "<init>", at = @At("RETURN"))
    private void accountsearch$resetQuery(CallbackInfo ci) {
        accountSearch = "";
        accountSearchCursor = -1;
    }

    @Inject(method = "initWidgets", at = @At("HEAD"))
    private void accountsearch$addSearchBox(CallbackInfo ci) {
        WTextBox box = add(theme.textBox(accountSearch, "Search accounts...")).expandX().widget();
        box.setFocused(true);

        if (accountSearchCursor >= 0 && accountSearchCursor <= accountSearch.length()) {
            accountsearch$setCursor(box, accountSearchCursor);
        } else {
            box.setCursorMax();
        }

        box.action = () -> {
            accountSearch = box.get();
            accountSearchCursor = accountsearch$getCursor(box);
            clear();
            initWidgets();
        };
    }
    
    @Redirect(
        method = "initWidgets",
        at = @At(
            value = "INVOKE",
            target = "Lmeteordevelopment/meteorclient/systems/accounts/Accounts;iterator()Ljava/util/Iterator;"
        )
    )
    private Iterator<Account<?>> accountsearch$filter(Accounts accounts) {
        String q = accountSearch.trim().toLowerCase(Locale.ROOT);
        if (q.isEmpty()) return accounts.iterator();

        List<Account<?>> matches = new ArrayList<>();
        for (Account<?> account : accounts) {
            if (account.getUsername().toLowerCase(Locale.ROOT).contains(q)) matches.add(account);
        }
        return matches.iterator();
    }
}

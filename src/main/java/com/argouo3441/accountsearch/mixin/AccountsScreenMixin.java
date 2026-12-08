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

import java.util.ArrayList;
import java.util.Iterator;
import java.util.List;
import java.util.Locale;

@Mixin(value = AccountsScreen.class, remap = false)
public abstract class AccountsScreenMixin extends WindowScreen {
    @Unique
    private static String accountSearch = "";

    public AccountsScreenMixin(GuiTheme theme, String title) {
        super(theme, title);
    }

    // Start with an empty search every time the screen is opened.
    @Inject(method = "<init>", at = @At("RETURN"))
    private void accountsearch$resetQuery(CallbackInfo ci) {
        accountSearch = "";
    }

    // Add the search box above the account list.
    @Inject(method = "initWidgets", at = @At("HEAD"))
    private void accountsearch$addSearchBox(CallbackInfo ci) {
        WTextBox box = add(theme.textBox(accountSearch, "Search accounts...")).expandX().widget();
        box.setFocused(true);
        box.setCursorMax(); // oops
        box.action = () -> {
            accountSearch = box.get();
            clear();
            initWidgets(); // same rebuild pattern the screen uses itself
        };
    }

    // Only iterate over accounts whose name contains the query.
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

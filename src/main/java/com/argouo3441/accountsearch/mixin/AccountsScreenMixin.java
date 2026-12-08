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

    // skidded from meteor
    @Unique
    private WTextBox accountsearch$box;

    public AccountsScreenMixin(GuiTheme theme, String title) {
        super(theme, title);
    }

    @Inject(method = "<init>", at = @At("RETURN"))
    private void accountsearch$resetQuery(CallbackInfo ci) {
        accountSearch = "";
        accountsearch$box = null;
    }

    // skidded logic from meteor
    @Inject(method = "initWidgets", at = @At("HEAD"))
    private void accountsearch$addSearchBox(CallbackInfo ci) {
        if (accountsearch$box == null) {
            WTextBox box = theme.textBox(accountSearch, "Search accounts...");
            box.setFocused(true);
            box.action = () -> {
                accountSearch = box.get();
                clear();
                initWidgets(); // same rebuild pattern the screen uses itself
            };
            accountsearch$box = box;
        }
        add(accountsearch$box).expandX();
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

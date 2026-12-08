package com.argouo3441.accountsearch;

import com.mojang.logging.LogUtils;
import meteordevelopment.meteorclient.addons.MeteorAddon;
import org.slf4j.Logger;

public class AccountSearchAddon extends MeteorAddon {
    public static final Logger LOG = LogUtils.getLogger();

    @Override
    public void onInitialize() {
        LOG.info("Account Search addon loaded");
    }

    @Override
    public String getPackage() {
        return "com.argouo3441.accountsearch";
    }
}

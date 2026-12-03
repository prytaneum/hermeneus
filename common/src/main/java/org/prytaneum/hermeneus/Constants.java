package org.prytaneum.hermeneus;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

public final class Constants {

    public static final String MOD_ID = "hermeneus";
    public static final String MOD_NAME = "Hermeneus";
    public static final Logger LOG = LoggerFactory.getLogger(MOD_NAME);
    public static final boolean DEBUG = Boolean.getBoolean(MOD_ID + ".debug");

    private Constants() {
    }
}

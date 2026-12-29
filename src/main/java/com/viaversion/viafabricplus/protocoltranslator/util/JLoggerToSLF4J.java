/*
 * This file is part of ViaFabricPlus - https://github.com/ViaVersion/ViaFabricPlus
 * Copyright (C) 2021-2027 the original authors
 *                         - Florian Reuth <git@florianreuth.de>
 *                         - RK_01/RaphiMC
 * Copyright (C) 2023-2027 ViaVersion and contributors
 *
 * This program is free software: you can redistribute it and/or modify
 * it under the terms of the GNU General Public License as published by
 * the Free Software Foundation, either version 3 of the License, or
 * (at your option) any later version.
 *
 * This program is distributed in the hope that it will be useful,
 * but WITHOUT ANY WARRANTY; without even the implied warranty of
 * MERCHANTABILITY or FITNESS FOR A PARTICULAR PURPOSE.  See the
 * GNU General Public License for more details.
 *
 * You should have received a copy of the GNU General Public License
 * along with this program.  If not, see <http://www.gnu.org/licenses/>.
 */
package com.viaversion.viafabricplus.protocoltranslator.util;

import java.text.MessageFormat;
import java.util.logging.Level;
import java.util.logging.LogRecord;
import java.util.logging.Logger;

public final class JLoggerToSLF4J extends Logger {

    private final org.slf4j.Logger base;

    public JLoggerToSLF4J(org.slf4j.Logger logger) {
        super("logger", null);
        this.base = logger;
    }

    @Override
    public void log(LogRecord record) {
        this.log(record.getLevel(), record.getMessage());
    }

    @Override
    public void log(Level level, String msg) {
        this.base.atLevel(toSLF4J(level)).log(msg);
    }

    @Override
    public void log(Level level, String msg, Object param1) {
        this.base.atLevel(toSLF4J(level)).setCause(param1 instanceof Throwable cause ? cause : null).log(msg, param1);
    }

    @Override
    public void log(Level level, String msg, Object[] params) {
        log(level, MessageFormat.format(msg, params));
    }

    @Override
    public void log(Level level, String msg, Throwable params) {
        this.base.atLevel(toSLF4J(level)).setCause(params).log(msg);
    }

    private static org.slf4j.event.Level toSLF4J(final Level level) {
        if (level == Level.FINE) {
            return org.slf4j.event.Level.DEBUG;
        } else if (level == Level.WARNING) {
            return org.slf4j.event.Level.WARN;
        } else if (level == Level.SEVERE) {
            return org.slf4j.event.Level.ERROR;
        } else if (level == Level.INFO) {
            return org.slf4j.event.Level.INFO;
        } else {
            return org.slf4j.event.Level.TRACE;
        }
    }

}

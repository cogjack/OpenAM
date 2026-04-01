/*
 * The contents of this file are subject to the terms of the Common Development and
 * Distribution License (the License). You may not use this file except in compliance with the
 * License.
 *
 * You can obtain a copy of the License at legal/CDDLv1.0.txt. See the License for the
 * specific language governing permission and limitations under the License.
 *
 * When distributing Covered Software, include this CDDL Header Notice in each file and include
 * the License file at legal/CDDLv1.0.txt. If applicable, add the following below the CDDL
 * Header, with the fields enclosed by brackets [] replaced by your own identifying
 * information: "Portions Copyrighted [year] [name of copyright owner]".
 *
 * Copyright 2022-2025 3A Systems, LLC.
 */

package com.sun.identity.authentication.modules.nt;

import com.iplanet.am.util.SystemProperties;
import com.sun.identity.authentication.service.AuthD;
import org.forgerock.guice.core.InjectorHolder;
import org.mockito.MockedStatic;
import org.mockito.Mockito;
import org.testng.annotations.DataProvider;
import org.testng.annotations.Test;

import static org.testng.Assert.assertEquals;

public class NTTest {

    @Test (dataProvider = "data-provider")
    public void testEncode(String string, String expected) {
        try (MockedStatic<SystemProperties> spMock = Mockito.mockStatic(SystemProperties.class);
             MockedStatic<InjectorHolder> ihMock = Mockito.mockStatic(InjectorHolder.class);
             MockedStatic<AuthD> authDMock = Mockito.mockStatic(AuthD.class)) {
            NT nt = new NT();
            String encoded = nt.escapeSpecial(string);
            assertEquals(encoded, expected);
        }
    }

    @DataProvider(name = "data-provider")
    public Object[][] dpMethod(){
        return new Object[][] {
                {"t\n\u0442", "t\\n\u0442"},
                {"t\\n\u0442", "t\\n\u0442"},
                {"\u0442\u0435\u0441\u0442", "\u0442\u0435\u0441\u0442"},
                {"test", "test"},
                {"\r\n", "\\r\\n"},
                {"\\\r\\\n", "\\\\r\\\\n"},
        };
    }
}

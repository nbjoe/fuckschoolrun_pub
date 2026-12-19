package com.acooldog.toolbox.location;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertTrue;

import com.acooldog.toolbox.utils.NmeaUtils;

import org.junit.Test;

public class NmeaGeneratorTest {
    @Test
    public void checksum_matchesNmeaExample() {
        assertEquals(
                "$GPRMC,081836,A,3751.65,S,14507.36,E,000.0,360.0,130998,011.3,E*62",
                NmeaUtils.withChecksum("GPRMC,081836,A,3751.65,S,14507.36,E,000.0,360.0,130998,011.3,E")
        );
    }

    @Test
    public void currentGenerator_formatsSouthernAndWesternHemispheres() {
        CompleteNmeaGenerator generator = new CompleteNmeaGenerator();
        String rmc = generator.generateGprmc(-36.667662, -117.027707, 1.2f, 90f, 1714262400000L);
        String gga = generator.generateGpgga(-36.667662, -117.027707, 55.4, 1714262400000L, 7, 0.9f);
        assertTrue(rmc, rmc.startsWith("$GPRMC,000000.00,A,3640.0597,S,11701.6624,W,2.3,90.0,280424"));
        assertTrue(gga, gga.startsWith("$GPGGA,000000.00,3640.0597,S,11701.6624,W,1,07,0.9,55.4,M"));
        assertTrue(NmeaUtils.hasValidChecksum(rmc));
        assertTrue(NmeaUtils.hasValidChecksum(gga));
    }
}

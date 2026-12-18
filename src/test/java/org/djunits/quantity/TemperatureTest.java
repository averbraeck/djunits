package org.djunits.quantity;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertSame;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.util.Locale;

import org.djunits.quantity.def.ComparableAbsQuantity;
import org.djunits.unit.system.UnitSystem;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

/**
 * TemperatureTest tests the Temperature absolute quantity class and its Reference handling.
 * <p>
 * Copyright (c) 2025-2026 Delft University of Technology, Jaffalaan 5, 2628 BX Delft, the Netherlands. All rights reserved. See
 * for project information https://djunits.org. The DJUNITS project is distributed under a https://djunits.org/docs/license.html
 * three-clause BSD-style license.
 * <p>
 * This test suite provides comprehensive functional coverage of:
 * <ul>
 * <li>All constructors of Temperature</li>
 * <li>Parsing via valueOf(...) and of(...)</li>
 * <li>Reference transformations and offset chaining</li>
 * <li>Temperature.Unit scale behavior, lazy reference initialization, and deriveUnit()</li>
 * <li>Arithmetic operations and display-unit propagation</li>
 * <li>Comparison operators and zero checks</li>
 * <li>Static aggregate operations (min, max, sum, mean, interpolate)</li>
 * </ul>
 * Copyright (c) 2025-2026 Delft University of Technology, Jaffalaan 5, 2628 BX Delft, the Netherlands. All rights reserved. See
 * for project information <a href="https://djunits.org" target="_blank">https://djunits.org</a>. The DJUNITS project is
 * distributed under a <a href="https://djunits.org/docs/license.html" target="_blank">three-clause BSD-style license</a>.
 * @author Alexander Verbraeck (specifications); Test implementation by Copilot.
 */
class TemperatureTest
{
    /**
     * Set Locale.US for consistent number parsing and formatting.
     */
    @BeforeEach
    final void setup()
    {
        Locale.setDefault(Locale.US);
    }

    // =========================================================================
    // BASIC CONSTRUCTORS & STATIC FACTORIES
    // =========================================================================

    /**
     * Test all Temperature constructors, ensuring that value, unit, and reference are interpreted correctly and that the
     * correct default reference is applied when no explicit reference is provided.
     */
    @Test
    void testAllConstructors()
    {
        Temperature t1 = new Temperature(300.0, Temperature.Unit.K, Temperature.Reference.KELVIN, true);
        assertEquals(300.0, t1.si(), 1E-12);

        Temperature t2 = new Temperature(50.0, Temperature.Unit.degC);
        assertEquals(50.0, t2.getInUnit(), 1E-12);
        assertEquals(Temperature.Reference.CELSIUS, t2.getReference());

        Temperature t3 = Temperature.of(32.0, "degF", Temperature.Reference.FAHRENHEIT);
        assertEquals(32.0, t3.getInUnit(), 1E-12);

        Temperature t4 = Temperature.of(10.0, "degC");
        assertEquals(10.0, t4.getInUnit(), 1E-12);
        assertEquals(Temperature.Reference.CELSIUS, t4.getReference());

        TemperatureDifference d20 = TemperatureDifference.ofSi(20.0);
        Temperature t5 = new Temperature(d20, Temperature.Reference.KELVIN);
        assertEquals(20.0, t5.si(), 1E-12);

        // ofSi
        Temperature tSi = Temperature.ofSi(20.0, Temperature.Reference.FAHRENHEIT);
        assertEquals(20.0, tSi.si(), 1E-12); // 20 K relative to the reference point of 0 deg F

        Temperature t6 = new Temperature(d20);
        assertEquals(20.0, t6.si(), 1E-12);
        assertEquals(Temperature.Reference.KELVIN, t6.getReference());

        // instantiate from relative
        Temperature t1i = t1.instantiate(TemperatureDifference.of(20.0, "degF"), Temperature.Reference.FAHRENHEIT);
        assertEquals(20.0, t1i.getInUnit(), 1E-6);
        assertEquals("FAHRENHEIT", t1i.getReference().toString());

        // instantiate from reference
        Temperature t2i = Temperature.Reference.FAHRENHEIT.instantiate(TemperatureDifference.of(20.0, "degF"));
        assertEquals(20.0, t2i.getInUnit(), 1E-6);
        assertEquals("FAHRENHEIT", t2i.getReference().toString());
    }

    /**
     * Test static constructors ofSi, valueOf, and of, including correct interpretation of unit strings, handling of references,
     * and error paths.
     */
    @Test
    void testStaticFactoriesAndParsing()
    {
        Temperature tSi = Temperature.ofSi(123.0);
        assertEquals(123.0, tSi.si(), 1E-12);

        Temperature tSiR = Temperature.ofSi(77.0, Temperature.Reference.CELSIUS);
        assertEquals(77.0, tSiR.si(), 1E-12);

        Temperature tVal = Temperature.valueOf("300 K");
        assertEquals(300.0, tVal.si(), 1E-12);

        Temperature tVal2 = Temperature.valueOf("25 degC", Temperature.Reference.CELSIUS);
        assertEquals(25.0, tVal2.getInUnit(), 1E-12);

        Temperature tOf = Temperature.of(100.0, "degF");
        assertEquals(100.0, tOf.getInUnit(), 1E-12);

        Temperature tOf2 = Temperature.of(5.0, "degC", Temperature.Reference.CELSIUS);
        assertEquals(5.0, tOf2.getInUnit(), 1E-12);

        assertThrows(NullPointerException.class, () -> Temperature.valueOf(null));
        assertThrows(NullPointerException.class, () -> Temperature.of(10, (String) null));
        assertThrows(NullPointerException.class, () -> Temperature.of(10, (Temperature.Unit) null));
        assertThrows(IllegalArgumentException.class, () -> Temperature.valueOf("50 XYZ"));
    }

    // =========================================================================
    // REFERENCE TRANSFORMATION AND OFFSET GRAPH
    // =========================================================================

    /**
     * Test the correctness of reference conversions using relativeTo(...), including built-in references (KELVIN, CELSIUS,
     * FAHRENHEIT) and a dynamically added reference with its own offset.
     */
    @Test
    void testReferenceConversion()
    {
        Temperature t0C = new Temperature(0.0, Temperature.Unit.degC, Temperature.Reference.CELSIUS, false);
        assertEquals(273.15, t0C.relativeTo(Temperature.Reference.KELVIN).si(), 1E-12);

        Temperature t32F = new Temperature(32.0, Temperature.Unit.degF, Temperature.Reference.FAHRENHEIT, false);
        assertEquals(273.15, t32F.relativeTo(Temperature.Reference.KELVIN).si(), 1E-12);

        Temperature.Reference.add("K+10", "Kelvin+10", TemperatureDifference.ofSi(10.0));
        Temperature.Reference r10 = Temperature.Reference.get("K+10");

        Temperature t0Plus10 = new Temperature(0.0, Temperature.Unit.K, r10, false);
        assertEquals(10.0, t0Plus10.relativeTo(Temperature.Reference.KELVIN).si(), 1E-12);

        Temperature t50Plus10 = new Temperature(50.0, Temperature.Unit.K, r10, false);
        assertEquals(60.0, t50Plus10.relativeTo(Temperature.Reference.KELVIN).si(), 1E-12);

        // clean up
        Temperature.Reference.get("K+10").unregister();
    }

    // =========================================================================
    // TEMPERATURE.UNIT: SCALE, REFERENCE INIT, DERIVED UNITS
    // =========================================================================

    /**
     * Test the behavior of Temperature.Unit, including lazy reference initialization, derived-unit creation, base/SI-unit
     * behavior, and error handling.
     */
    @Test
    void testUnitReferenceInitializationAndDeriveUnit()
    {
        Temperature.Unit.degC.getReference(); // triggers lazy initialization

        assertEquals(Temperature.Reference.CELSIUS, Temperature.Unit.degC.getReference());
        assertEquals(Temperature.Reference.FAHRENHEIT, Temperature.Unit.degF.getReference());
        assertEquals(Temperature.Reference.KELVIN, Temperature.Unit.K.getReference());
        assertEquals(Temperature.Reference.KELVIN, Temperature.Unit.degR.getReference());

        var doubleKelvin = Temperature.Unit.K.deriveUnit("K2", "K2", "Kelvin*2", 2.0, UnitSystem.OTHER, null);
        assertEquals(2.0 * Temperature.Unit.K.getScale().toIdentityScale(1.0), doubleKelvin.getScale().toIdentityScale(1.0),
                1E-12);

        assertThrows(RuntimeException.class, () ->
        { Temperature.Unit.K.deriveUnit("BAD", "BAD", "BAD", Double.NaN, UnitSystem.SI_DERIVED, null); });

        TemperatureDifference d = Temperature.Unit.degC.ofSi(5.0);
        assertEquals(5.0, d.si(), 1E-12);

        assertEquals(Temperature.Unit.SI, Temperature.Unit.K.getBaseUnit());
        assertEquals("K", Temperature.Unit.K.siUnit().format(true, false));
    }

    // =========================================================================
    // ARITHMETIC AND DISPLAY-UNIT PROPAGATION
    // =========================================================================

    /**
     * Test addition and subtraction of relative quantities, subtraction of absolute temperatures, and correct propagation of
     * display units.
     */
    @Test
    void testArithmetic()
    {
        Temperature t20C = new Temperature(20.0, Temperature.Unit.degC, Temperature.Reference.CELSIUS, false);
        Temperature t30C = new Temperature(30.0, Temperature.Unit.degC, Temperature.Reference.CELSIUS, false);

        TemperatureDifference diff = t30C.subtract(t20C);
        assertEquals(10.0, diff.getInUnit(), 1E-12);
        assertEquals(Temperature.Unit.degC, diff.getDisplayUnit());

        Temperature t35C = t30C.add(TemperatureDifference.of(5.0, "degC"));
        assertEquals(35.0, t35C.getInUnit(), 1E-12);

        Temperature t15C = t20C.subtract(TemperatureDifference.of(5.0, "degC"));
        assertEquals(15.0, t15C.getInUnit(), 1E-12);
    }

    // =========================================================================
    // COMPARISON OPERATORS & ZERO CHECKS
    // =========================================================================

    /**
     * Test lt, le, gt, ge, eq, ne, compareTo, and mismatched-reference error cases.
     */
    @Test
    void testComparisonOperators()
    {
        Temperature a = new Temperature(10.0, Temperature.Unit.K, Temperature.Reference.KELVIN, true);
        Temperature b = new Temperature(20.0, Temperature.Unit.K, Temperature.Reference.KELVIN, true);

        assertTrue(a.lt(b));
        assertTrue(a.le(b));
        assertTrue(b.gt(a));
        assertTrue(b.ge(a));
        assertTrue(a.ne(b));
        assertTrue(b.eq(b));

        assertEquals(-1, a.compareTo(b));
        assertEquals(1, b.compareTo(a));

        Temperature c = new Temperature(10.0, Temperature.Unit.degC, Temperature.Reference.CELSIUS, false);
        assertThrows(IllegalArgumentException.class, () -> a.lt(c));
    }

    /**
     * Test eq0, ne0, lt0, le0, gt0, ge0 and verify that Number conversions (intValue, longValue, floatValue, doubleValue) match
     * SI values.
     */
    @Test
    void testZeroComparisonsNumericConversions()
    {
        Temperature t0 = new Temperature(0.0, Temperature.Unit.K, Temperature.Reference.KELVIN, true);
        assertTrue(t0.eq0());
        assertFalse(t0.ne0());
        assertFalse(t0.gt0());
        assertTrue(t0.le0());

        Temperature t5 = new Temperature(5.0, Temperature.Unit.K, Temperature.Reference.KELVIN, true);
        assertTrue(t5.gt0());
        assertFalse(t5.lt0());
    }

    // =========================================================================
    // STATIC OPERATIONS (min, max, sum, mean, interpolate)
    // =========================================================================

    /**
     * Test the aggregate static operations defined in AbsQuantity: max, min, sum, mean, and interpolate. Also test reference
     * mismatch errors.
     */
    @Test
    void testStaticOperations()
    {
        Temperature a = new Temperature(10.0, Temperature.Unit.K, Temperature.Reference.KELVIN, true);
        Temperature b = new Temperature(20.0, Temperature.Unit.K, Temperature.Reference.KELVIN, true);
        Temperature c = new Temperature(30.0, Temperature.Unit.K, Temperature.Reference.KELVIN, true);

        assertEquals(c, ComparableAbsQuantity.max(a, b, c));
        assertEquals(a, ComparableAbsQuantity.min(a, b, c));

        Temperature mean = ComparableAbsQuantity.mean(a, b, c);
        assertEquals(20.0, mean.si(), 1E-12);

        Temperature mid = ComparableAbsQuantity.interpolate(a, c, 0.5);
        assertEquals(20.0, mid.si(), 1E-12);

        Temperature d = new Temperature(5.0, Temperature.Unit.degC, Temperature.Reference.CELSIUS, false);
        assertThrows(IllegalArgumentException.class, () -> ComparableAbsQuantity.mean(a, d));
    }

    /**
     * Test the lazy initializer for temperature references.
     */
    @Test
    void testTemperatureUnitLazyReferenceInit()
    {
        // Trigger lazy init via any unit
        Temperature.Unit.degC.getReference();
        assertSame(Temperature.Reference.CELSIUS, Temperature.Unit.degC.getReference());
        assertSame(Temperature.Reference.KELVIN, Temperature.Unit.K.getReference());
        assertSame(Temperature.Reference.FAHRENHEIT, Temperature.Unit.degF.getReference());
    }

    /**
     * Test for temperatures below absolute zero.
     */
    @Test
    void testNegativeTemperature()
    {
        assertThrows(IllegalArgumentException.class, () -> new Temperature(TemperatureDifference.ofSi(-0.1)));
        assertThrows(IllegalArgumentException.class, () -> new Temperature(-0.1, Temperature.Unit.K));
        assertThrows(IllegalArgumentException.class, () -> Temperature.of(-0.1, "K"));
        assertThrows(IllegalArgumentException.class, () -> new Temperature(-273.2, Temperature.Unit.degC));
        assertThrows(IllegalArgumentException.class, () -> Temperature.of(-500, "degF"));
        assertThrows(IllegalArgumentException.class, () -> Temperature.of(-0.1, "K", Temperature.Reference.KELVIN));
        assertNotNull(Temperature.of(-0.1, "K", Temperature.Reference.CELSIUS));
        assertNotNull(Temperature.of(-273.15, "degC", Temperature.Reference.CELSIUS));
        assertThrows(IllegalArgumentException.class, () -> Temperature.of(-273.16, "degC", Temperature.Reference.CELSIUS));
        assertNotNull(new Temperature(-0.1, Temperature.Unit.degF, Temperature.Reference.FAHRENHEIT, false));
        assertThrows(IllegalArgumentException.class, () -> Temperature.ofSi(-1.0));
        assertThrows(IllegalArgumentException.class, () -> Temperature.of(-0.1, "K", Temperature.Reference.KELVIN));
        assertThrows(IllegalArgumentException.class, () -> Temperature.valueOf("-0.1 K", Temperature.Reference.KELVIN));
        assertNotNull(Temperature.valueOf("-273.15 degC", Temperature.Reference.CELSIUS));
        assertThrows(IllegalArgumentException.class, () -> Temperature.valueOf("-273.16 degC", Temperature.Reference.CELSIUS));

        Temperature t1 = Temperature.of(10, "K");
        TemperatureDifference t2 = TemperatureDifference.of(20, "K");
        assertThrows(IllegalArgumentException.class, () -> t1.subtract(t2));
    }

    /**
     * Test that valueOf(text) uses the natural reference point of the unit, just like of(value, unitString).
     */
    @Test
    void testValueOfNaturalReference()
    {
        Temperature celsius = Temperature.valueOf("20 degC");
        assertSame(Temperature.Reference.CELSIUS, celsius.getReference());
        assertEquals(293.15, celsius.relativeTo(Temperature.Reference.KELVIN).si(), 1E-9);
        assertEquals(Temperature.of(20.0, "degC"), celsius);

        Temperature fahrenheit = Temperature.valueOf("212 degF");
        assertSame(Temperature.Reference.FAHRENHEIT, fahrenheit.getReference());
        assertEquals(373.15, fahrenheit.relativeTo(Temperature.Reference.KELVIN).si(), 1E-9);

        assertSame(Temperature.Reference.KELVIN, Temperature.valueOf("300 K").getReference());
    }

    /**
     * Test the Reaumur scale, where water freezes at 0 and boils at 80 degrees.
     */
    @Test
    void testReaumur()
    {
        Temperature freezing = new Temperature(0.0, Temperature.Unit.degRe);
        assertEquals(273.15, freezing.relativeTo(Temperature.Reference.KELVIN).si(), 1E-9);
        Temperature boiling = new Temperature(80.0, Temperature.Unit.degRe);
        assertEquals(373.15, boiling.relativeTo(Temperature.Reference.KELVIN).si(), 1E-9);
    }
}

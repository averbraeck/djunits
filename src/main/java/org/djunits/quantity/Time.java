package org.djunits.quantity;

import org.djunits.quantity.def.AbstractReference;
import org.djunits.quantity.def.ComparableAbsQuantity;
import org.djunits.quantity.def.Quantity;

/**
 * Time is the absolute equivalent of Duration, and can, e.g., represent a calendar date with a zero. Note that built-in time
 * references are independent; DJUNITS does not embed calendar calculations.
 * <p>
 * Copyright (c) 2025-2026 Delft University of Technology, Jaffalaan 5, 2628 BX Delft, the Netherlands. All rights reserved. See
 * for project information <a href="https://djunits.org" target="_blank">https://djunits.org</a>. The DJUNITS project is
 * distributed under a <a href="https://djunits.org/docs/license.html" target="_blank">three-clause BSD-style license</a>.
 * @author Alexander Verbraeck
 */
public class Time extends ComparableAbsQuantity<Time, Duration, Time.Reference>
{
    /** */
    private static final long serialVersionUID = 600L;

    /**
     * Instantiate a Time quantity with an SI or base value, or a value expressed in a unit, and a reference point.
     * @param value the duration value, either expressed in the SI unit, or in the provided unit, relative to the reference
     *            point
     * @param unit the duration display unit or unit
     * @param reference the reference point of this time
     * @param useSi when true, value is taken as the SI value; when false, value is expressed in the unit
     */
    public Time(final double value, final Duration.Unit unit, final Reference reference, final boolean useSi)
    {
        super(new Duration(value, unit, useSi), reference);
    }

    /**
     * Instantiate a Time quantity with a value expressed in a unit, and a reference point.
     * @param value the duration value in the provided unit, relative to the reference point
     * @param unit the duration display unit or unit
     * @param reference the reference point of this time
     */
    public Time(final double value, final Duration.Unit unit, final Reference reference)
    {
        this(value, unit, reference, false);
    }

    /**
     * Instantiate a Time instance based on an duration and a reference point.
     * @param duration the duration, relative to the reference point
     * @param reference the reference point of this time
     */
    public Time(final Duration duration, final Reference reference)
    {
        super(duration, reference);
    }

    /**
     * Return a Time instance based on an SI value and a reference point.
     * @param si the duration si value, relative to the reference point
     * @param reference the reference point of this time
     * @return the Time instance based on an SI value
     */
    public static Time ofSi(final double si, final Reference reference)
    {
        return new Time(si, Duration.Unit.SI, reference, true);
    }

    /**
     * Return a Time instance based on an SI value and a reference point, with a display unit.
     * @param si the duration si value, relative to the reference point
     * @param displayUnit the display unit
     * @param reference the reference point of this time
     * @return the Time instance based on an SI value
     */
    public static Time ofSi(final double si, final Duration.Unit displayUnit, final Reference reference)
    {
        return new Time(si, displayUnit, reference, true);
    }

    @Override
    public Time instantiate(final Duration duration, final Reference reference)
    {
        return new Time(duration, reference);
    }

    /**
     * Returns a Time representation of a textual representation of a value with a unit. The String representation that can be
     * parsed is the double value in the unit, followed by a localized or English abbreviation of the unit. Spaces are allowed,
     * but not required, between the value and the unit.
     * @param text the textual representation to parse into a Time
     * @param reference the reference point of this time
     * @return the Scalar representation of the value in its unit
     * @throws IllegalArgumentException when the text cannot be parsed
     * @throws NullPointerException when the text argument is null
     */
    public static Time valueOf(final String text, final Reference reference)
    {
        return new Time(Quantity.valueOf(text, Duration.ZERO), reference);
    }

    /**
     * Returns a Time based on a value expressed in the unit.
     * @param valueInUnit the value, expressed in the unit
     * @param unit the unit in which the relative value is expressed
     * @param reference the reference point of this Time
     * @return the Scalar representation of the value in its unit
     * @throws NullPointerException when the unit is null
     */
    public static Time of(final double valueInUnit, final Duration.Unit unit, final Reference reference)
    {
        return new Time(Duration.of(valueInUnit, unit), reference);
    }

    /**
     * Returns a Time based on a value and the textual representation of the unit, which can be localized.
     * @param valueInUnit the value, expressed in the unit as given by unitString
     * @param unitString the textual representation of the unit
     * @param reference the reference point of this time
     * @return the Scalar representation of the value in its unit
     * @throws IllegalArgumentException when the unit cannot be parsed or is incorrect
     * @throws NullPointerException when the unitString argument is null
     */
    public static Time of(final double valueInUnit, final String unitString, final Reference reference)
    {
        return new Time(Quantity.of(valueInUnit, unitString, Duration.ZERO), reference);
    }

    @Override
    public Duration subtract(final Time other)
    {
        var otherRef = other.relativeTo(getReference());
        return Duration.ofSi(si() - otherRef.si(), getQuantity().getDisplayUnit());
    }

    @Override
    public Time add(final Duration other)
    {
        return new Time(Duration.ofSi(si() + other.si(), getQuantity().getDisplayUnit()), getReference());
    }

    @Override
    public Time subtract(final Duration other)
    {
        return new Time(Duration.ofSi(si() - other.si(), getQuantity().getDisplayUnit()), getReference());
    }

    /**
     * The reference class to define a reference point for the time. Note that built-in time references are independent; DJUNITS
     * does not embed calendar calculations.
     */
    public static final class Reference extends AbstractReference<Reference, Time, Duration>
    {
        /** Gregorian. */
        public static final Reference GREGORIAN = new Reference("GREGORIAN", "Gregorian time origin (1-1-0001)");

        /** Unix. */
        public static final Reference UNIX = new Reference("UNIX", "UNIX epoch, 1-1-1970, 00:00 GMT");

        /** GPS. */
        public static final Reference GPS = new Reference("GPS", "GPS epoch, 6-1-1980");

        /**
         * Define a new reference point for the time, with an offset value to another reference.
         * @param id the id
         * @param name the name or explanation
         * @param offset the offset w.r.t. offsetReference
         * @param offsetReference the reference to which the offset is relative
         */
        public Reference(final String id, final String name, final Duration offset, final Reference offsetReference)
        {
            super(id, name, offset, offsetReference);
        }

        /**
         * Define a new reference point for the time without an offset to a base reference.
         * @param id the id
         * @param name the name or explanation
         */
        public Reference(final String id, final String name)
        {
            super(id, name, Duration.ZERO, null);
        }

        /**
         * Define a new reference point for the time, with an offset value to another reference.
         * @param id the id
         * @param name the name or explanation
         * @param offset the offset w.r.t. offsetReference
         * @param offsetReference the reference to which the offset is relative
         */
        public static void add(final String id, final String name, final Duration offset, final Reference offsetReference)
        {
            new Reference(id, name, offset, offsetReference);
        }

        /**
         * Define a new reference point for the time without an offset to a base reference.
         * @param id the id
         * @param name the name or explanation
         */
        public static void add(final String id, final String name)
        {
            new Reference(id, name);
        }

        /**
         * Get a reference point for the time, based on its id. Return null when the id could not be found.
         * @param id the id
         * @return the Time.Reference object
         */
        public static Reference get(final String id)
        {
            return AbstractReference.get(Time.Reference.class, id);
        }

        @Override
        public Time instantiate(final Duration duration)
        {
            return new Time(duration, this);
        }
    }
}

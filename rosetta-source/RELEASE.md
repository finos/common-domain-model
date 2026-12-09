# Day Count Calculations -- CAL/252 Business-Day Counts

## Background

CAL/252 requires the number of business days in a calculation period divided by 252. The previous YearFraction implementation used calendar days. For the Brazil settlement holiday fixture over 2024-01-02 to 2025-01-02, this produced 366/252 instead of 253/252.

## Changes

BusinessDaysBetween counts business days over [startDate, endDate), using IsBusinessDay and host-supplied BusinessCenterHolidays. Equal dates produce zero; reversed dates are rejected. YearFraction accepts an optional businessDaysInPeriod input, which is required for CAL_252. CalculateYearFraction supplies it for CAL_252 using adjusted period dates and the payout's resolved business centers, including references. DayCountBasis and YearFractionForOneDay are unchanged.

## Compatibility

The generated YearFraction signature gains an argument. Direct callers and custom implementations must update their signatures; other day-count conventions may pass null. CAL_252 requires an explicit business-day count. This change does not provide holiday data: hosts must supply the applicable calendar. Recursive counting follows the existing AddBusinessDays pattern and is subject to the runtime's recursion limits for long periods.

## References

- Issue: https://github.com/finos/common-domain-model/issues/5446
- Pull request: https://github.com/finos/common-domain-model/pull/5447

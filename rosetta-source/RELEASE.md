# Day Count Calculations -- CAL/252 Business-Day Counts

## Background

CAL/252 requires the number of business days in a calculation period divided by 252. The previous YearFraction implementation used calendar days. For the Brazil settlement holiday fixture over 2024-01-02 to 2025-01-02, this produced 366/252 instead of 253/252.

## Changes

BusinessDaysBetween counts business days over [startDate, endDate), testing each date with IsBusinessDay, so weekends and host-supplied BusinessCenterHolidays apply as elsewhere in the model. It is a codeImplementation with a plain loop (BusinessDaysBetweenImpl), so long periods such as a 30-year CAL/252 leg do not recurse once per day. Equal dates produce zero; reversed dates are rejected. YearFraction accepts an optional businessDaysInPeriod input, which is required for CAL_252. CalculateYearFraction supplies it for CAL_252 using adjusted period dates and the business centers of the payout's calculationPeriodDatesAdjustments, including references. For CAL_252, CalculateYearFraction now requires those adjustments to resolve to at least one business center: without one, only weekends would be excluded and the count would be wrong. DayCountBasis and YearFractionForOneDay are unchanged.

## Compatibility

The generated YearFraction signature gains an argument. Direct callers and custom implementations must update their signatures; other day-count conventions may pass null. Callers that invoke YearFraction for CAL_252 outside CalculateYearFraction must compute the count themselves, as BusinessDaysBetween(startDate, endDate, businessCenters), and pass it as businessDaysInPeriod; YearFraction no longer falls back to calendar days. Hosts that bind their own implementations should bind BusinessDaysBetween as well (CdmRuntimeModule binds BusinessDaysBetweenImpl). This change does not provide holiday data: hosts must supply the applicable calendar through BusinessCenterHolidays.

## References

- Issue: https://github.com/finos/common-domain-model/issues/5446
- Pull request: https://github.com/finos/common-domain-model/pull/5447

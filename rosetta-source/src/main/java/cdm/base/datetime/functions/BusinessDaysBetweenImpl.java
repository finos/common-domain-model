package cdm.base.datetime.functions;

import com.rosetta.model.lib.records.Date;

import javax.inject.Inject;
import java.time.LocalDate;
import java.util.List;

/**
 * Counts business days in [startDate, endDate) with a loop, so that long periods
 * (for example a 30-year CAL/252 leg) do not recurse once per calendar day.
 * Each date is tested with IsBusinessDay, so weekends and BusinessCenterHolidays
 * apply exactly as elsewhere in the model.
 */
public class BusinessDaysBetweenImpl extends BusinessDaysBetween {

    @Inject
    private IsBusinessDay isBusinessDay;

    @Override
    protected Integer doEvaluate(Date startDate, Date endDate, List<String> businessCenters) {
        if (startDate == null || endDate == null) {
            return null;
        }
        LocalDate end = endDate.toLocalDate();
        int count = 0;
        for (LocalDate day = startDate.toLocalDate(); day.isBefore(end); day = day.plusDays(1)) {
            if (Boolean.TRUE.equals(isBusinessDay.evaluate(Date.of(day), businessCenters))) {
                count++;
            }
        }
        return count;
    }
}

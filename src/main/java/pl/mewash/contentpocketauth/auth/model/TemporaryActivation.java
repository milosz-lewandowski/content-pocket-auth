package pl.mewash.contentpocketauth.auth.model;

import jakarta.persistence.DiscriminatorValue;
import jakarta.persistence.Entity;
import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;
import lombok.*;

@Entity
@DiscriminatorValue("TEMPORARY")
@Getter @NoArgsConstructor
public final class TemporaryActivation extends Activation {

    @Enumerated(EnumType.STRING)
    private Period period;

    public TemporaryActivation(String code, Period period) {
        super(code, Status.AVAILABLE);
        this.period = period;
    }

    @Override
    public String getPeriodDescription() {
        return period.getAccessDescription();
    }

    @RequiredArgsConstructor
    public enum Period {
        TWO_WEEKS(java.time.Period.ofWeeks(2), "access for 2 weeks since activation date"),
        ONE_MONTH(java.time.Period.ofMonths(1), "access for 1 month since activation date"),
        THREE_MONTHS(java.time.Period.ofMonths(3), "access for 3 months since activation date");

        @Getter final private java.time.Period value;
        @Getter(AccessLevel.PACKAGE) private final String accessDescription;
    }
}

package pl.mewash.contentpocketauth.auth.model;

import jakarta.persistence.DiscriminatorValue;
import jakarta.persistence.Entity;
import lombok.Getter;
import lombok.NoArgsConstructor;

@Entity
@DiscriminatorValue("PERMANENT")
@Getter @NoArgsConstructor
public final class PermanentActivation extends Activation {

    public PermanentActivation(String code) {
        super(code, Status.AVAILABLE);
    }

    @Override
    public String getPeriodDescription() {
        return "unlimited (permanent) access";
    }
}

package com.mockinterview.policy;

import com.mockinterview.entity.enums.PracticeMode;
import com.mockinterview.exception.AppException;
import com.mockinterview.exception.ErrorCode;
import jakarta.enterprise.context.ApplicationScoped;
import jakarta.enterprise.inject.Instance;
import jakarta.inject.Inject;

/** Factory: the ModePolicy bean for a practice mode. */
@ApplicationScoped
public class ModePolicyFactory {

    @Inject
    Instance<ModePolicy> policies;

    public ModePolicy forMode(PracticeMode mode) {
        return policies.stream().filter(p -> p.mode() == mode).findFirst()
                .orElseThrow(() -> new AppException(ErrorCode.INTERNAL, mode));
    }
}

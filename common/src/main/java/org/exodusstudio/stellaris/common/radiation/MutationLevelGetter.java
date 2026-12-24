package org.exodusstudio.stellaris.common.radiation;

public interface MutationLevelGetter {

    void setMutationState(MutationState state);

    MutationState getMutationState();
}

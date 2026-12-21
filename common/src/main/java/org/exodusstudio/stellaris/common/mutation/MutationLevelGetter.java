package org.exodusstudio.stellaris.common.mutation;

public interface MutationLevelGetter {

    void setMutationState(MutationState state);

    MutationState getMutationState();
}

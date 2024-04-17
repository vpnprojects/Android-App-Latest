package com.view.VPNView.ui.logs

import com.gentlebreeze.vpn.sdk.features.create.data.failure.DataFailure

class InsufficientRepositoryResourcesFailure : DataFailure(
    "A Context is required to perform operation"
)
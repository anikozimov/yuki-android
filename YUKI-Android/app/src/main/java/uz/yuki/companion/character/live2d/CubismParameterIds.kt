package uz.yuki.companion.character.live2d

object CubismParameterIds {
    const val PARAM_ANGLE_X = "ParamAngleX"
    const val PARAM_ANGLE_Y = "ParamAngleY"
    const val PARAM_ANGLE_Z = "ParamAngleZ"
    const val PARAM_EYE_L_OPEN = "ParamEyeLOpen"
    const val PARAM_EYE_R_OPEN = "ParamEyeROpen"
    const val PARAM_EYE_L_SMILE = "ParamEyeLSmile"
    const val PARAM_EYE_R_SMILE = "ParamEyeRSmile"
    const val PARAM_EYE_BALL_X = "ParamEyeBallX"
    const val PARAM_EYE_BALL_Y = "ParamEyeBallY"
    const val PARAM_BROW_L_Y = "ParamBrowLY"
    const val PARAM_BROW_R_Y = "ParamBrowRY"
    const val PARAM_MOUTH_FORM = "ParamMouthForm"
    const val PARAM_MOUTH_OPEN_Y = "ParamMouthOpenY"
    const val PARAM_CHEEK = "ParamCheek"
    const val PARAM_BREATH = "ParamBreath"
    const val PARAM_HAIR_FRONT = "ParamHairFront"
    const val PARAM_HAIR_SIDE = "ParamHairSide"
    const val PARAM_HAIR_BACK = "ParamHairBack"
    const val PARAM_BODY_ANGLE_X = "ParamBodyAngleX"
    const val PARAM_BODY_ANGLE_Y = "ParamBodyAngleY"
    const val PARAM_BODY_ANGLE_Z = "ParamBodyAngleZ"
    const val PARAM_ARM_L_A = "ParamArmLA"
    const val PARAM_ARM_R_A = "ParamArmRA"
    const val PARAM_LEG_L = "ParamLegL"
    const val PARAM_LEG_R = "ParamLegR"
    const val PARAM_SKIRT = "ParamSkirt"
}

data class YukiParameterFrame(
    val angleX: Float = 0f,
    val angleY: Float = 0f,
    val angleZ: Float = 0f,
    val eyeLOpen: Float = 1f,
    val eyeROpen: Float = 1f,
    val eyeLSmile: Float = 0f,
    val eyeRSmile: Float = 0f,
    val eyeBallX: Float = 0f,
    val eyeBallY: Float = 0f,
    val browLY: Float = 0f,
    val browRY: Float = 0f,
    val mouthForm: Float = 0.2f,
    val mouthOpenY: Float = 0f,
    val cheek: Float = 0.25f,
    val breath: Float = 0f,
    val hairFront: Float = 0f,
    val hairSide: Float = 0f,
    val hairBack: Float = 0f,
    val bodyAngleX: Float = 0f,
    val bodyAngleY: Float = 0f,
    val bodyAngleZ: Float = 0f,
    val armLA: Float = 0f,
    val armRA: Float = 0f,
    val legL: Float = 0f,
    val legR: Float = 0f,
    val skirt: Float = 0f,
    val bodyOffsetY: Float = 0f,
    val facingRight: Boolean = true,
    val isSitting: Boolean = false,
    val isSleeping: Boolean = false,
    val isPeeking: Boolean = false
)

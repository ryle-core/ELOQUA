
package com.ryle.eloqua.Data

import com.ryle.eloqua.Models.EmergencyPhrase
import com.ryle.eloqua.Models.Expression
import com.ryle.eloqua.R

object ExpressionData {

    val categories: List<String> = listOf(
        "All",
        "Food and drinks",
        "Basic needs",
        "Emotions",
        "Emergencies"
    )

    val categoriesSw: List<String> = listOf(
        "Zote",
        "Chakula na vinywaji",
        "Mahitaji ya msingi",
        "Hisia",
        "Dharura"
    )

    val defaultExpressions = listOf(
        Expression(
            id = "exp_1",
            label = "Water",
            labelSw = "Maji",
            category = "Food and drinks",
            imageRes = R.drawable.ic_water
        ),
        Expression(
            id = "exp_2",
            label = "Food",
            labelSw = "Chakula",
            category = "Food and drinks",
            imageRes = R.drawable.ic_food
        ),
        Expression(
            id = "exp_3",
            label = "Tea",
            labelSw = "Chai",
            category = "Food and drinks",
            imageRes = R.drawable.ic_tea
        ),
        Expression(
            id = "exp_4",
            label = "Toilet",
            labelSw = "Choo",
            category = "Basic needs",
            imageRes = R.drawable.ic_toilet
        ),
        Expression(
            id = "exp_5",
            label = "Sleep",
            labelSw = "Kulala",
            category = "Basic needs",
            imageRes = R.drawable.ic_sleep
        ),
        Expression(
            id = "exp_6",
            label = "Help me",
            labelSw = "Nisaidie",
            category = "Basic needs",
            imageRes = R.drawable.ic_help
        ),
        Expression(
            id = "exp_7",
            label = "Happy",
            labelSw = "Nina furaha",
            category = "Emotions",
            imageRes = R.drawable.ic_happy
        ),
        Expression(
            id = "exp_8",
            label = "In pain",
            labelSw = "Nina maumivu",
            category = "Emotions",
            imageRes = R.drawable.ic_pain
        ),
        Expression(
            id = "exp_9",
            label = "Tired",
            labelSw = "Nimechoka",
            category = "Emotions",
            imageRes = R.drawable.ic_tired
        ),
        Expression(
            id = "exp_10",
            label = "Call Doctor",
            labelSw = "Mpigie daktari",
            category = "Emergencies",
            imageRes = R.drawable.ic_doctor
        ),
        Expression(
            id = "exp_11",
            label = "Cannot breathe",
            labelSw = "Nashindwa kupumua",
            category = "Emergencies",
            imageRes = R.drawable.ic_emergency
        )
    )

    val defaultEmergencies = listOf(
        EmergencyPhrase(
            id = "emg_1",
            text = "Emergency! I need medical help immediately.",
            textSw = "Dharura! Nahitaji msaada wa matibabu mara moja.",
            isDefault = true
        ),
        EmergencyPhrase(
            id = "emg_2",
            text = "Please call my emergency contact.",
            textSw = "Tafadhali mpigie mtu wangu wa dharura.",
            isDefault = true
        ),
        EmergencyPhrase(
            id = "emg_3",
            text = "I am having difficulty breathing.",
            textSw = "Ninapata shida kupumua.",
            isDefault = true
        ),
        EmergencyPhrase(
            id = "emg_4",
            text = "I am lost, please help me.",
            textSw = "Nimepotea. Tafadhali nisaidie.",
            isDefault = true
        )
    )
}

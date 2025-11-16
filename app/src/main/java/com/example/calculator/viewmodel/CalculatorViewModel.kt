package com.example.calculator.viewmodel

import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.lifecycle.ViewModel
import com.example.calculator.data.CalculatorAction
import com.example.calculator.data.CalculatorState

class CalculatorViewModel: ViewModel() {

    var state by mutableStateOf(CalculatorState())
        private set

    fun onAction(action: CalculatorAction) {
        when(action) {
            is CalculatorAction.Number -> enterNumber(action.number)
            is CalculatorAction.Decimal -> enterDecimal()
            is CalculatorAction.Clear -> state = CalculatorState()
            is CalculatorAction.Delete -> performDeletion()
            is CalculatorAction.CalculatorOperation.Add -> enterOperation(CalculatorAction.CalculatorOperation.Add)
            is CalculatorAction.CalculatorOperation.Subtract -> enterOperation(CalculatorAction.CalculatorOperation.Subtract)
            is CalculatorAction.CalculatorOperation.Multiply -> enterOperation(CalculatorAction.CalculatorOperation.Multiply)
            is CalculatorAction.CalculatorOperation.Divide -> enterOperation(CalculatorAction.CalculatorOperation.Divide)
            is CalculatorAction.Calculate -> performCalculation()


        }
    }

    private fun enterOperation(calculatorOperation: CalculatorAction.CalculatorOperation) {
        if (state.number1.isNotBlank()) {
            state = state.copy(operation = calculatorOperation)
        }
    }

    private fun enterNumber(number: Int) {
        if (state.operation == null) {
            if (state.number1.length >= MAX_NUM_LENGTH) {
                return
            }
            state = state.copy(
                number1 = state.number1 + number
            )
            return
        }
        if (state.number2.length >= MAX_NUM_LENGTH) {
            return
        }
        state = state.copy(
            number2 = state.number2 + number
        )
    }

    private fun enterDecimal() {
        if (state.operation == null && !state.number1.contains(".") && state.number1.isNotBlank()) {
            state = state.copy(
                number1 = state.number1 + "."
            )
            return
        }
        if (!state.number2.contains(".") && state.number2.isNotBlank()) {
            state = state.copy(
                number2 = state.number2 + "."
            )
        }
    }

    private fun performDeletion() {
        when {
            state.number2.isNotBlank() -> state = state.copy(
                number2 = state.number2.dropLast(1)
            )
            state.operation != null -> state = state.copy(
                operation = null
            )
            state.number1.isNotBlank() -> state = state.copy(
                number1 = state.number1.dropLast(1)
            )
        }
    }

    private fun performCalculation() {
        val number1 = state.number1.toDoubleOrNull()
        val number2 = state.number2.toDoubleOrNull()
        if (number1 != null && number2 != null) {
            val result = when (state.operation) {
                is CalculatorAction.CalculatorOperation.Add -> number1 + number2
                is CalculatorAction.CalculatorOperation.Subtract -> number1 - number2
                is CalculatorAction.CalculatorOperation.Multiply -> number1 * number2
                is CalculatorAction.CalculatorOperation.Divide -> number1 / number2
                else -> null
        }
            state = state.copy(
                number1 = result.toString().take(15),
                number2 = "",
                operation = null
            )
        }
    }

    companion object {
        private const val MAX_NUM_LENGTH = 8
    }

}
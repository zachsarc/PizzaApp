package com.example.pizzaapp

import android.os.Bundle
import android.view.View
import android.widget.Button
import android.widget.CheckBox
import android.widget.ImageView
import android.widget.RadioGroup
import android.widget.SeekBar
import android.widget.Switch
import android.widget.TextView
import android.widget.Toast
import androidx.activity.enableEdgeToEdge
import androidx.appcompat.app.AppCompatActivity
import androidx.core.view.ViewCompat
import androidx.core.view.WindowInsetsCompat

class MainActivity : AppCompatActivity() {
    private lateinit var qtyText: TextView
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContentView(R.layout.activity_main)
        ViewCompat.setOnApplyWindowInsetsListener(findViewById(R.id.main)) { v, insets ->
            val systemBars = insets.getInsets(WindowInsetsCompat.Type.systemBars())
            v.setPadding(systemBars.left, systemBars.top, systemBars.right, systemBars.bottom)
            insets
        }

        // Set quantity to 1 upon open
        qtyText = findViewById(R.id.qtyText)
        qtyText.text = "1"

        // Topping Charges
        val toppingIds = listOf(
            R.id.tomatoesCheck,
            R.id.mushroomCheck,
            R.id.olivesCheck,
            R.id.spinachCheck
            )

        val toppings = toppingIds.map {findViewById<CheckBox>(it)}

        val typeGroup = findViewById<RadioGroup>(R.id.typeGroup)
        val sizeGroup = findViewById<RadioGroup>(R.id.pizzaSizeGroup)
        val deliverySwitch = findViewById<Switch>(R.id.DeliverySwitch)
        val tipBar = findViewById<SeekBar>(R.id.TipBar)

        typeGroup.setOnCheckedChangeListener { _, _ -> recalculateTotal() }
        sizeGroup.setOnCheckedChangeListener { _, _ -> recalculateTotal() }
        deliverySwitch.setOnCheckedChangeListener { _, _ -> recalculateTotal() }

        toppings.forEach { cb ->
            cb.setOnCheckedChangeListener { _, _ -> recalculateTotal() }
        }

        tipBar.setOnSeekBarChangeListener(object : SeekBar.OnSeekBarChangeListener {
            override fun onProgressChanged(seekBar: SeekBar?, progress: Int, fromUser: Boolean) {
                val tipProgressTextView = findViewById<TextView>(R.id.TipProgress)
                tipProgressTextView.text = getString(R.string.percentage, progress)
                recalculateTotal()
            }
            override fun onStartTrackingTouch(seekBar: SeekBar?) {}
            override fun onStopTrackingTouch(seekBar: SeekBar?) {}
        })

        recalculateTotal()

    }

    // Price Constants
    private val toppingPrice = 1.68
    private val deliveryFee = 3.00
    private val taxRate = 0.0635

    // Current Selections
    fun radioButtonClick(view: View) {
        val imageOfSelectedPizza = when (view.id) {
            R.id.Pepperoni -> R.drawable.pepperoni
            R.id.BbqChicken -> R.drawable.bbq_chicken
            R.id.Margherita -> R.drawable.margherita
            R.id.Hawaiian -> R.drawable.hawaiian
            else -> R.drawable.pizza_crust
        }
        findViewById<ImageView>(R.id.PizzaType).setImageResource(imageOfSelectedPizza)
    }

    fun basePriceForType(checkedId: Int): Double {
        return when (checkedId) {
            R.id.Pepperoni -> 0.0
            R.id.BbqChicken -> 0.0
            R.id.Margherita -> 0.0
            R.id.Hawaiian -> 0.0
            else -> 0.0
        }
    }

    fun chargeForSize(checkedId: Int): Double {
        return when (checkedId) {
            R.id.small -> 10.29
            R.id.medium -> 12.59
            R.id.large -> 14.89
            else -> 0.0
        }
    }

    fun quantityChange(view: View) {
        var curQty = qtyText.text.toString().toIntOrNull() ?: 1
        when(view.id) {
            R.id.decrementButton -> {
                curQty = (curQty - 1).coerceAtLeast(1) // 1 Pizza minimum
            }
            R.id.incrementButton -> {
                curQty = (curQty + 1).coerceAtMost(20) // 20 Pizza maximum
            }
        }
        qtyText.text = curQty.toString()
        recalculateTotal()
    }
    
    fun orderButton(view: View) {
        Toast.makeText(this, "Your order has been placed and should be ready in 12 minutes", Toast.LENGTH_SHORT).show()
    }

    fun resetOrder(view: View) {
        // Reset Pizza Type selection and image
        findViewById<RadioGroup>(R.id.typeGroup).clearCheck()
        findViewById<ImageView>(R.id.PizzaType).setImageResource(R.drawable.pizza_crust)

        // Reset Pizza Size selection
        findViewById<RadioGroup>(R.id.pizzaSizeGroup).check(R.id.small)

        // Uncheck all toppings
        findViewById<CheckBox>(R.id.tomatoesCheck).isChecked = false
        findViewById<CheckBox>(R.id.mushroomCheck).isChecked = false
        findViewById<CheckBox>(R.id.olivesCheck).isChecked = false
        findViewById<CheckBox>(R.id.spinachCheck).isChecked = false

        // Reset quantity
        qtyText.text = "1"

        // Reset delivery switch
        findViewById<Switch>(R.id.DeliverySwitch).isChecked = false

        // Reset tip
        findViewById<SeekBar>(R.id.TipBar).progress = 0

        // Recalculate total to update UI
        recalculateTotal()

        Toast.makeText(this, "Your order has been reset", Toast.LENGTH_SHORT).show()
    }

    private fun recalculateTotal() {
        val typeGroup = findViewById<RadioGroup>(R.id.typeGroup)
        val sizeGroup = findViewById<RadioGroup>(R.id.pizzaSizeGroup)

        val cbTomatoes = findViewById<CheckBox>(R.id.tomatoesCheck)
        val cbMushrooms = findViewById<CheckBox>(R.id.mushroomCheck)
        val cbOlives = findViewById<CheckBox>(R.id.olivesCheck)
        val cbSpinach = findViewById<CheckBox>(R.id.spinachCheck)

        val qtyText = findViewById<TextView>(R.id.qtyText)
        val deliverySwitch = findViewById<Switch>(R.id.DeliverySwitch)
        if (deliverySwitch.isChecked) {
            deliverySwitch.text = getString(R.string.delivery_yes, deliveryFee)
        } else  {
            deliverySwitch.text = getString(R.string.delivery_no)
        }
        val tipSlide = findViewById<SeekBar>(R.id.TipBar)

        val subtotal = findViewById<TextView>(R.id.SubtotalValue)
        val tax = findViewById<TextView>(R.id.TaxValue)
        val tip = findViewById<TextView>(R.id.TipValue)
        val total = findViewById<TextView>(R.id.TotalValue)

        val qty = qtyText.text.toString().toIntOrNull() ?: 1

        val base = basePriceForType(typeGroup.checkedRadioButtonId)
        val sizeUpcharge = chargeForSize(sizeGroup.checkedRadioButtonId)

        val toppingCount = listOf(cbTomatoes, cbMushrooms, cbOlives, cbSpinach).count { it.isChecked }
        val toppingsCost = toppingCount * toppingPrice

        val pizzaSubtotalPerOne = base + sizeUpcharge + toppingsCost
        val subTotal = pizzaSubtotalPerOne * qty

        val delivery = if (deliverySwitch.isChecked) deliveryFee else 0.0
        val taxableAmount = subTotal + delivery
        val taxes = taxableAmount * taxRate

        val tipPercentage = tipSlide.progress / 100.0
        val tipped = taxableAmount * tipPercentage

        subtotal.text = getString(R.string.currency_format, subTotal)
        tax.text = getString(R.string.currency_format, taxes)
        tip.text = getString(R.string.currency_format, tipped)
        total.text = getString(R.string.currency_format, taxableAmount + taxes + tipped)
    }
}

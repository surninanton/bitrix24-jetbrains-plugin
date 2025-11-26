package com.bitrix24.workday

import com.intellij.openapi.options.Configurable
import com.intellij.openapi.options.ConfigurationException
import com.intellij.ui.components.JBLabel
import com.intellij.ui.components.JBTextField
import com.intellij.util.ui.FormBuilder
import javax.swing.JComponent
import javax.swing.JPanel

class Bitrix24SettingsConfigurable : Configurable {
    private var webhookField: JBTextField? = null
    private val bitrixService = Bitrix24Service.getInstance()

    override fun getDisplayName() = "Bitrix24"

    override fun createComponent(): JComponent {
        webhookField = JBTextField(bitrixService.getWebhookUrl(), 50)

        return FormBuilder.createFormBuilder()
            .addLabeledComponent(
                JBLabel("Webhook URL:"),
                webhookField!!,
                1,
                false
            )
            .addComponentFillVertically(JPanel(), 0)
            .panel
    }

    override fun isModified(): Boolean {
        return webhookField?.text != bitrixService.getWebhookUrl()
    }

    @Throws(ConfigurationException::class)
    override fun apply() {
        val url = webhookField?.text?.trim() ?: ""

        if (url.isNotEmpty() && !url.startsWith("http://") && !url.startsWith("https://")) {
            throw ConfigurationException("URL должен начинаться с http:// или https://")
        }

        bitrixService.setWebhookUrl(url)
    }

    override fun reset() {
        webhookField?.text = bitrixService.getWebhookUrl()
    }

    override fun disposeUIResources() {
        webhookField = null
    }
}
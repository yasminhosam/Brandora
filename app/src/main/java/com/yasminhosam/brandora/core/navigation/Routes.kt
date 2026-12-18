package com.yasminhosam.brandora.core.navigation

import java.net.URLEncoder

object Routes {
    // Auth
    const val LOGIN = "login"
    const val REGISTER = "register"
    const val FORGOT_PASSWORD = "forgot_password"
    // Static route on purpose: recovery is driven by an emailed OTP, so no reset
    // token ever appears in navigation.
    const val RESET_PASSWORD = "reset_password?email={email}"

    // Encode the value so addresses containing '+', '&' or '#' survive navigation intact.
    fun resetPassword(email: String = "") =
        "reset_password?email=${URLEncoder.encode(email, Charsets.UTF_8.name())}"

    // Onboarding
    const val BUSINESS_CREATE = "business/create"

    // Bottom-bar tabs
    const val HOME = "home"
    const val DASHBOARD = "dashboard"
    // Orders is the nested graph route and the tab route; the bar stays visible on detail.
    const val ORDERS = "orders"
    const val ORDERS_LIST = "orders/list?filter={filter}"
    const val ORDERS_LIST_PATH = "orders/list"
    const val ORDER_DETAIL = "orders/{orderId}"
    const val ORDER_CREATE = "orders/new/{messageId}?conversationId={conversationId}"
    const val ORDER_EDIT = "orders/edit/{orderId}"
    // Products doubles as the nested graph route, so the tab keeps a single route.
    const val PRODUCTS = "products"

    // Products graph destinations. Browse is the tab root; detail, editors, the variant
    // screens and inventory are real destinations so the bottom bar hides on them and system
    // back pops one screen at a time.
    const val PRODUCTS_BROWSE = "products/browse"
    const val PRODUCT_DETAIL = "products/detail/{productId}"
    const val PRODUCT_CREATE = "products/new"
    const val PRODUCT_EDIT = "products/edit/{productId}"
    const val VARIANT_CREATE = "products/variant/new/{productId}"
    const val VARIANT_EDIT = "products/variant/edit/{productId}/{variantId}"
    const val VARIANT_INVENTORY = "products/inventory/{productId}/{variantId}"

    // Import flow: one nested graph, opened from Home or Products, or automatically on first
    // run after business creation (onboarding = true, which is what offers the Skip action).
    const val IMPORT_GRAPH = "import?onboarding={onboarding}"
    const val UPLOAD = "import/upload"
    const val MAPPING = "import/mapping/{importId}"
    const val VALIDATE = "import/validate/{importId}"
    const val PREVIEW = "import/preview/{importId}"
    const val RESULT = "import/result/{importId}"

    // Working hours: one screen, optional onboarding flag (true right after the import)
    const val WORKING_HOURS = "working_hours?onboarding={onboarding}"

    fun workingHours(onboarding: Boolean = false) = "working_hours?onboarding=$onboarding"

    // Business Profile & Settings
    const val PROFILE = "profile"
    const val SETTINGS = "settings"

    // Inbox: one nested graph opened from a Home card (list -> chat)
    const val INBOX_GRAPH = "inbox"
    const val INBOX = "inbox/list"
    const val CHAT = "inbox/chat/{conversationId}"

    fun chat(conversationId: String) = "inbox/chat/$conversationId"

    // Customers: one nested graph opened from Home or Dashboard (list -> detail)
    const val CUSTOMERS_GRAPH = "customers"
    const val CUSTOMERS = "customers/list"
    const val CUSTOMER_DETAIL = "customers/detail/{customerId}"

    fun customer(customerId: String) = "customers/detail/$customerId"

    fun ordersList(filter: String? = null) =
        if (filter.isNullOrBlank()) ORDERS_LIST_PATH
        else "$ORDERS_LIST_PATH?filter=${URLEncoder.encode(filter, Charsets.UTF_8.name())}"

    fun order(orderId: String) = "orders/$orderId"

    fun orderCreate(messageId: String, conversationId: String = "") =
        "orders/new/$messageId?conversationId=${URLEncoder.encode(conversationId, Charsets.UTF_8.name())}"

    fun orderEdit(orderId: String) = "orders/edit/$orderId"

    fun product(productId: String) = "products/detail/$productId"

    fun productEdit(productId: String) = "products/edit/$productId"

    fun variantCreate(productId: String) = "products/variant/new/$productId"

    fun variantEdit(productId: String, variantId: String) =
        "products/variant/edit/$productId/$variantId"

    fun inventory(productId: String, variantId: String) =
        "products/inventory/$productId/$variantId"

    fun importGraph(onboarding: Boolean = false) = "import?onboarding=$onboarding"

    fun mapping(importId: String) = "import/mapping/$importId"
    fun validate(importId: String) = "import/validate/$importId"
    fun preview(importId: String) = "import/preview/$importId"
    fun result(importId: String) = "import/result/$importId"
}
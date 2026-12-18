package com.example.utsmobileaplikasion.data

import com.example.utsmobileaplikasion.model.BudgetItem
import com.example.utsmobileaplikasion.model.MateItem
import com.example.utsmobileaplikasion.model.RoutineBillItem
import com.example.utsmobileaplikasion.model.TransactionItem
import com.example.utsmobileaplikasion.model.TransactionType
import com.example.utsmobileaplikasion.viewmodel.SplitBillItemModel
import org.json.JSONObject

/** Konversi model aplikasi <-> JSON yang disimpan di SQLite dan Firestore. */
object Codec {
    private fun JSONObject.str(key: String): String? =
        if (has(key) && !isNull(key)) getString(key) else null

    // ---- Transaksi ----
    fun encode(t: TransactionItem) = JSONObject()
        .put("title", t.title).put("amount", t.amount).put("category", t.category)
        .put("date", t.date).put("type", t.type.name).toString()

    fun decodeTransaction(r: Record): TransactionItem? = try {
        val j = JSONObject(r.json)
        TransactionItem(
            id = r.id,
            title = j.getString("title"),
            amount = j.getDouble("amount"),
            category = j.getString("category"),
            date = DateLabels.resolve(j.getString("date"), r.createdAt),
            type = TransactionType.valueOf(j.getString("type"))
        )
    } catch (e: Exception) { null }

    // ---- Budget ----
    fun encode(b: BudgetItem) = JSONObject()
        .put("categoryName", b.categoryName).put("spent", b.spent).put("limit", b.limit)
        .put("isLunas", b.isLunas).put("warningMessage", b.warningMessage).toString()

    fun decodeBudget(r: Record): BudgetItem? = try {
        val j = JSONObject(r.json)
        BudgetItem(
            id = r.id,
            categoryName = j.getString("categoryName"),
            spent = j.getDouble("spent"),
            limit = j.getDouble("limit"),
            isLunas = j.optBoolean("isLunas", false),
            warningMessage = j.str("warningMessage")
        )
    } catch (e: Exception) { null }

    // ---- Mates ----
    fun encode(m: MateItem) = JSONObject()
        .put("name", m.name).put("amount", m.amount).put("isOwedByMe", m.isOwedByMe)
        .put("activityTitle", m.activityTitle).put("date", m.date).put("phone", m.phone)
        .put("email", m.email).put("accountNumber", m.accountNumber).put("note", m.note).toString()

    fun decodeMate(r: Record): MateItem? = try {
        val j = JSONObject(r.json)
        MateItem(
            id = r.id,
            name = j.getString("name"),
            amount = j.getDouble("amount"),
            isOwedByMe = j.getBoolean("isOwedByMe"),
            activityTitle = j.optString("activityTitle", ""),
            date = DateLabels.resolve(j.optString("date", "Hari ini"), r.createdAt),
            phone = j.optString("phone", ""),
            email = j.optString("email", ""),
            accountNumber = j.optString("accountNumber", ""),
            note = j.optString("note", "")
        )
    } catch (e: Exception) { null }

    // ---- Tagihan rutin ----
    fun encode(b: RoutineBillItem) = JSONObject()
        .put("title", b.title).put("amount", b.amount).put("dueDate", b.dueDate)
        .put("categoryType", b.categoryType).put("isPaid", b.isPaid).toString()

    fun decodeRoutineBill(r: Record): RoutineBillItem? = try {
        val j = JSONObject(r.json)
        RoutineBillItem(
            id = r.id,
            title = j.getString("title"),
            amount = j.getDouble("amount"),
            dueDate = j.optString("dueDate", ""),
            categoryType = j.optString("categoryType", "Tagihan"),
            isPaid = j.optBoolean("isPaid", false)
        )
    } catch (e: Exception) { null }

    // ---- Split bill ----
    fun encode(s: SplitBillItemModel) = JSONObject()
        .put("title", s.title).put("totalAmount", s.totalAmount).put("splitCategory", s.splitCategory)
        .put("friendName", s.friendName).put("userAmount", s.userAmount).put("friendAmount", s.friendAmount)
        .put("description", s.description).put("date", s.date).toString()

    fun decodeSplitBill(r: Record): SplitBillItemModel? = try {
        val j = JSONObject(r.json)
        SplitBillItemModel(
            id = r.id,
            title = j.getString("title"),
            totalAmount = j.getDouble("totalAmount"),
            splitCategory = j.optString("splitCategory", "Bagi rata"),
            friendName = j.optString("friendName", ""),
            userAmount = j.getDouble("userAmount"),
            friendAmount = j.getDouble("friendAmount"),
            description = j.optString("description", ""),
            date = DateLabels.resolve(j.optString("date", "Hari ini"), r.createdAt)
        )
    } catch (e: Exception) { null }

    // ---- Pengaturan & profil ----
    data class Settings(val biometric: Boolean, val notification: Boolean, val threshold: Int, val darkMode: Boolean)

    fun encode(s: Settings) = JSONObject()
        .put("biometric", s.biometric).put("notification", s.notification)
        .put("threshold", s.threshold).put("darkMode", s.darkMode).toString()

    fun decodeSettings(r: Record): Settings? = try {
        val j = JSONObject(r.json)
        Settings(
            biometric = j.optBoolean("biometric", false),
            notification = j.optBoolean("notification", true),
            threshold = j.optInt("threshold", 90),
            darkMode = j.optBoolean("darkMode", false)
        )
    } catch (e: Exception) { null }

    data class Profile(val name: String, val university: String, val photo: String?)

    fun encode(p: Profile) = JSONObject()
        .put("name", p.name).put("university", p.university).put("photo", p.photo).toString()

    fun decodeProfile(r: Record): Profile? = try {
        val j = JSONObject(r.json)
        Profile(j.optString("name", ""), j.optString("university", ""), j.str("photo"))
    } catch (e: Exception) { null }
}

package com.nhom3.wordstep.reminder

import java.util.Calendar
import java.util.TimeZone

data class ReminderMessage(val title: String, val body: String)

object ReminderMessages {

    val all: List<ReminderMessage> = listOf(
        ReminderMessage("Từ vựng đang nhớ bạn 🥺", "10 từ vẫn ngồi chờ. Tụi nó bắt đầu nghi ngờ tình cảm của bạn rồi đó."),
        ReminderMessage("Ê, 5 phút thôi mà?", "Lướt điện thoại 2 tiếng được thì học 5 phút cũng được chứ nhỉ? 👀"),
        ReminderMessage("Thông báo này sẽ không tự biến mất đâu 😤", "...À thật ra là có. Nhưng lương tâm của bạn thì không."),
        ReminderMessage("Apple, Bread, Milk đang xếp hàng", "Tụi nó đứng chờ từ chiều rồi. Bạn định để tụi nó đứng tới bao giờ?"),
        ReminderMessage("WordStep hơi buồn một chút 😢", "Không sao đâu, mình quen bị bỏ rơi rồi. Nhưng học 5 phút thì mình vui lắm."),
        ReminderMessage("Đây là lời nhắc lịch sự cuối cùng.", "Lần sau mình không lịch sự nữa đâu. Vào học đi. 🙂"),
        ReminderMessage("Quiz 5 câu. 2 phút. Không trốn được.", "Mình tính hết rồi. Bạn không còn lý do nào đâu."),
        ReminderMessage("Tin nóng 📰", "Một người dùng WordStep tiếp tục \"để mai học\". Chuyên gia nhận định: mai cũng không học."),
        ReminderMessage("Tiếng Anh không tự bay vào đầu đâu", "Mình đã thử nhét giúp bạn rồi. Không được. Bạn phải tự mở app."),
        ReminderMessage("Bạn ơi, bạn còn đó không? 👻", "Lâu rồi không thấy bạn ôn bài. Gõ cửa 5 phút thôi mà."),
        ReminderMessage("Flashcard lật tới chóng mặt rồi", "Tụi nó tự lật qua lật lại vì chờ bạn. Vào lật giúp một vòng đi."),
        ReminderMessage("Bạn đang né mình đúng không? 🤨", "Mình thấy bạn mở app khác rồi đó. Mở WordStep chỉ mất 1 giây thôi."),
    )

    fun forDay(nowMillis: Long, timeZone: TimeZone = TimeZone.getDefault()): ReminderMessage {
        val calendar = Calendar.getInstance(timeZone).apply { timeInMillis = nowMillis }
        val dayIndex = calendar.get(Calendar.YEAR) * 366 + calendar.get(Calendar.DAY_OF_YEAR)
        return all[dayIndex % all.size]
    }
}

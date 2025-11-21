import java.io.File

class ContactManager {
    private val contacts = mutableListOf<Contact>()
    private val groups = mutableListOf<ContactGroup>()
    private var nextId = 1

    // Регулярные выражения для валидации
    private val phoneRegex = Regex("^\\+?\\d{10,15}\$")
    private val emailRegex = Regex("^[\\w.-]+@[\\w.-]+\\.\\w{2,}\$")

    fun loadFromFiles() {
        if (File("contacts.txt").exists()) {
            File("contacts.txt").forEachLine { line ->
                val parts = line.split("|")
                if (parts.size >= 6) {
                    contacts.add(Contact(parts[0].toInt(), parts[1], parts[2], parts[3], parts[4], parts[5]))
                    nextId = maxOf(nextId, parts[0].toInt() + 1)
                }
            }
        }
        if (File("groups.txt").exists()) {
            File("groups.txt").forEachLine { line ->
                val parts = line.split("|")
                if (parts.size >= 2) {
                    groups.add(ContactGroup(parts[0], parts[1]))
                }
            }
        }
    }

    fun saveToFiles() {
        File("contacts.txt").bufferedWriter().use { out ->
            contacts.forEach {
                out.write("${it.id}|${it.name}|${it.phone}|${it.email}|${it.group}|${it.notes}\n")
            }
        }
        File("groups.txt").bufferedWriter().use { out ->
            groups.forEach {
                out.write("${it.name}|${it.description}\n")
            }
        }
    }

    fun addGroup(name: String, description: String) {
        if (groups.any { it.name == name }) {
            println("Группа с таким именем уже существует.")
            return
        }
        groups.add(ContactGroup(name, description))
        println("Группа добавлена.")
    }

    fun listGroups() {
        if (groups.isEmpty()) {
            println("Список групп пуст.")
            return
        }
        groups.forEach { println("Группа: ${it.name}, Описание: ${it.description}") }
    }

    fun removeGroup(name: String) {
        if (groups.removeIf { it.name == name }) {
            // При удалении группы убрать группу у контактов
            contacts.replaceAll { if (it.group == name) it.copy(group = "") else it }
            println("Группа удалена.")
        } else {
            println("Группа не найдена.")
        }
    }

    fun addContact(name: String, phone: String, email: String, group: String, notes: String = "") {
        if (!phoneRegex.matches(phone)) {
            println("Неверный формат номера телефона.")
            return
        }
        if (!emailRegex.matches(email)) {
            println("Неверный формат email.")
            return
        }
        if (group.isNotEmpty() && groups.none { it.name == group }) {
            println("Группа \"$group\" не существует, создайте группу сначала.")
            return
        }
        contacts.add(Contact(nextId++, name, phone, email, group, notes))
        println("Контакт добавлен.")
    }

    fun listContacts() {
        if (contacts.isEmpty()) {
            println("Нет контактов.")
            return
        }
        contacts.forEach {
            println("Id: ${it.id}, Имя: ${it.name}, Телефон: ${it.phone}, Email: ${it.email}, Группа: ${it.group}, Заметки: ${it.notes}")
        }
    }

    fun searchContacts(query: String) {
        val results = contacts.filter {
            it.name.contains(query, ignoreCase = true) ||
                    it.phone.contains(query) ||
                    it.group.contains(query, ignoreCase = true)
        }
        if (results.isEmpty()) {
            println("Контакты не найдены.")
        } else {
            results.forEach {
                println("Id: ${it.id}, Имя: ${it.name}, Телефон: ${it.phone}, Email: ${it.email}, Группа: ${it.group}, Заметки: ${it.notes}")
            }
        }
    }

    fun exportGroup(groupName: String, filename: String) {
        val groupContacts = contacts.filter { it.group == groupName }
        if (groupContacts.isEmpty()) {
            println("Контакты в группе \"$groupName\" не найдены.")
            return
        }
        File(filename).bufferedWriter().use { out ->
            groupContacts.forEach {
                out.write("${it.id}|${it.name}|${it.phone}|${it.email}|${it.group}|${it.notes}\n")
            }
        }
        println("Контакты группы \"$groupName\" экспортированы в файл $filename.")
    }

    fun importContacts(filename: String) {
        if (!File(filename).exists()) {
            println("Файл $filename не найден.")
            return
        }
        File(filename).forEachLine { line ->
            val parts = line.split("|")
            if (parts.size >= 6) {
                val id = nextId++
                val name = parts[1]
                val phone = parts[2]
                val email = parts[3]
                val group = parts[4]
                val notes = parts[5]
                if (phoneRegex.matches(phone) && emailRegex.matches(email)) {
                    if (group.isEmpty() || groups.any { it.name == group }) {
                        contacts.add(Contact(id, name, phone, email, group, notes))
                    }
                }
            }
        }
        println("Контакты импортированы из файла $filename.")
    }
}
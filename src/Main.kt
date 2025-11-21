fun main() {
    val manager = ContactManager()
    manager.loadFromFiles()
    while (true) {
        println("\n=== КОНТАКТЫ ===")
        println("1. Все контакты")
        println("2. Добавить контакт")
        println("3. Поиск контакта")
        println("4. Управление группами")
        println("5. Экспорт группы")
        println("6. Импорт контактов")
        println("0. Выход")
        print("Выберите пункт меню: ")
        when (readLine()?.trim()) {
            "1" -> manager.listContacts()
            "2" -> {
                print("Имя: "); val name = readLine() ?: ""
                print("Телефон: "); val phone = readLine() ?: ""
                print("Email: "); val email = readLine() ?: ""
                print("Группа: "); val group = readLine() ?: ""
                print("Заметки (необязательно): "); val notes = readLine() ?: ""
                manager.addContact(name, phone, email, group, notes)
                manager.saveToFiles()
            }
            "3" -> {
                print("Введите поисковый запрос (имя, телефон, группа): ")
                val query = readLine() ?: ""
                manager.searchContacts(query)
            }
            "4" -> {
                while (true) {
                    println("\n--- Управление группами ---")
                    println("1. Показать группы")
                    println("2. Добавить группу")
                    println("3. Удалить группу")
                    println("0. Назад")
                    print("Выберите пункт: ")
                    when (readLine()?.trim()) {
                        "1" -> manager.listGroups()
                        "2" -> {
                            print("Название группы: ")
                            val name = readLine() ?: ""
                            print("Описание: ")
                            val desc = readLine() ?: ""
                            manager.addGroup(name, desc)
                            manager.saveToFiles()
                        }
                        "3" -> {
                            print("Название группы для удаления: ")
                            val name = readLine() ?: ""
                            manager.removeGroup(name)
                            manager.saveToFiles()
                        }
                        "0" -> break
                        else -> println("Неверный пункт меню.")
                    }
                }
            }
            "5" -> {
                print("Введите название группы для экспорта: ")
                val groupName = readLine() ?: ""
                print("Введите имя файла для экспорта: ")
                val filename = readLine() ?: ""
                manager.exportGroup(groupName, filename)
            }
            "6" -> {
                print("Введите имя файла для импорта: ")
                val filename = readLine() ?: ""
                manager.importContacts(filename)
                manager.saveToFiles()
            }
            "0" -> {
                println("Выход.")
                break
            }
            else -> println("Неверный пункт меню.")
        }
    }
}

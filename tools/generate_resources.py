#!/usr/bin/env python3
"""Генерирует языковые файлы, модели, рецепты, достижения и текстуры. Запуск из корня проекта (нужен Pillow)."""
import json, pathlib
from PIL import Image, ImageDraw

RES = pathlib.Path("src/main/resources")
ASSETS, DATA = RES / "assets/wtf", RES / "data/wtf"

def dump(path, obj):
    path.parent.mkdir(parents=True, exist_ok=True)
    path.write_text(json.dumps(obj, ensure_ascii=False, indent=2) + "\n", encoding="utf-8")

lang = {}
def variants(prefix, *lines):
    for i, line in enumerate(lines):
        lang[f"{prefix}.{i}"] = line

lang.update({
    "wtf.prefix": "[???]",
    "itemGroup.wtf": "Что здесь происходит?!",
})

ITEMS = {
    "authority_stick": ("Палка авторитета", ["Мобы уважают того, кто держит палку.", "Почему — не уточняется."]),
    "air_bucket": ("Ведро воздуха", ["Свежий. Местный. Без ГМО.", "Уже был вокруг вас, но теперь в ведре."]),
    "legendary_stone": ("Легендарный камень", [
        "Выкован в недрах эпохи, которой не было.", "Семь королей спорили за право его не трогать.",
        "Драконы, увидев его, пожимали плечами.", "Мудрецы изучали камень сорок лет",
        "и пришли к выводу, что это камень.", "Способности: нет.", "Побочные эффекты: тоже нет."]),
    "rubber_chicken": ("Резиновая курица", ["Ударьте друга.", "Дружба не пострадает. Друг тоже."]),
    "pocket_creeper": ("Карманный крипер", ["ПКМ по другу: он услышит шипение за спиной.", "ПКМ в воздух: услышите вы. Зачем?"]),
    "whoopee_cushion": ("Подушка с сюрпризом", ["ПКМ по другу — и ждите, пока он присядет.", "Узнают все. Это часть замысла."]),
    "boss_feather": ("Перо Повелителя Кур", ["Трофей победителя.", "ПКМ: лёгкость и куриная прыть на 30 секунд.", "Курица вас запомнила."]),
}
for item_id, (name, lore) in ITEMS.items():
    lang[f"item.wtf.{item_id}"] = name
    for i, line in enumerate(lore):
        lang[f"item.wtf.{item_id}.lore.{i}"] = line

EVENTS = {
    "sheep_stare": "Овечий взгляд", "cow_stalker": "Корова-сталкер", "coward_creeper": "Крипер-трус",
    "trader_zombie": "Зомби-коммерсант", "chicken_boss": "Курица-босс", "animal_disco": "Скотодискотека",
    "hat_fashion": "Неделя высокой моды", "villager_gossip": "Деревенские сплетни", "item_rename": "Переименование вещей",
    "tree_sounds": "Подозрительные деревья", "chicken_rain": "Куриный дождь", "parcel": "Посылка с неба",
    "fake_achievement": "Сомнительное достижение", "narrator": "Голос за кадром", "low_gravity": "Гравитация в отпуске",
    "size_change": "Не тот размер", "fake_creeper": "Ложный крипер", "swap_places": "Рокировка",
}
for k, v in EVENTS.items():
    lang[f"wtf.event.{k}"] = v

lang["wtf.sheep.start"] = "Все овцы поблизости (%s шт.) одновременно повернулись к вам. Без объяснений."
variants("wtf.sheep.hint", "Они всё ещё смотрят.", "Ни одна не моргнула.", "Кажется, они чего-то ждут.", "Бе.")
variants("wtf.cow.start", "Одна корова проявляет к вам нездоровый интерес.", "Корова вас узнала. Вы её — нет.", "Му. (Переводится как «я иду».)")
variants("wtf.cow.hint", "Корова смотрит.", "Корова всё ещё здесь.", "Корова делает пометки.", "Не оборачивайтесь. Хотя уже поздно.", "Корова знает, где вы спите.")
variants("wtf.creeper.scream", "Крипер: НЕ ПОДХОДИ! У МЕНЯ ПОРОХ!", "Крипер: ААА, ЧЕЛОВЕК!", "Крипер: я просто мимо шёл, честно!", "Крипер: мама говорила не разговаривать с игроками!")

lang["wtf.trader.name"] = "Зомби-коммерсант"
lang["wtf.trader.format"] = "<Зомби-коммерсант> %s"
lang["wtf.trader.price"] = "<Зомби-коммерсант> Изумруд. Один. Торг мозгами уместен. (ПКМ с изумрудом в руке)"
lang["wtf.trader.offended"] = "<Зомби-коммерсант> Ах так?! Жалобная книга закрыта. Как и лавка."
variants("wtf.trader.pitch", "Гнилая плоть! Почти свежая!", "Не ешь. Покупай!", "Ыыы... то есть добрый день. Интересуетесь вложениями?",
         "Только сегодня: грязь по цене изумруда!", "Я раньше был жителем. Привычка.", "Гарантия — до первого рассвета.")
variants("wtf.trader.sold", "Отличный выбор! Возврата нет.", "Вы только что переплатили. Приходите ещё.", "Это антиквариат. Из моего кармана.",
         "С вами приятно иметь дело. И пахнуть рядом.", "Чек не выдаю: рука отвалится.")

lang["wtf.boss.name"] = "Повелительница Кур Клавдия"
lang["wtf.boss.title"] = "КУРИЦА"
lang["wtf.boss.subtitle"] = "Теперь это ваша проблема"
lang["wtf.boss.leave"] = "Клавдии стало скучно. Она уменьшилась и ушла по делам."
lang["wtf.boss.defeated"] = "Клавдия повержена. Яичница никогда не будет прежней."
variants("wtf.boss.taunt", "Клавдия: КО.", "Клавдия вспоминает все съеденные вами крылышки.", "Клавдия: кто был раньше? Я.",
         "Клавдия требует пшена и извинений.", "Клавдия смотрит на вас сверху вниз. Буквально.")

lang["wtf.disco.title"] = "ДИСКОТЕКА"
lang["wtf.disco.subtitle"] = "Скот пришёл отдохнуть"
lang["wtf.disco.end"] = "Музыка кончилась. Все делают вид, что ничего не было."
lang["wtf.hats.start"] = "Местные жители и нежить открыли неделю высокой моды."
lang["wtf.gossip.format"] = "<Житель> %s"
variants("wtf.gossip",
    "А %s опять бил деревья голыми руками.", "Видели, как %s спит в чужой кровати?", "Говорят, %s боится темноты.",
    "%s должен мне изумруд. Морально.", "Тише, %s рядом. Делаем вид, что обсуждаем погоду.",
    "У %s в сундуках такой бардак...", "Я слышал, %s ест сырую картошку.", "%s смотрит на нас. Мычите естественнее.",
    "Моя корова говорит, что %s странный.", "Хм. Хм-хм. (О вас, %s. Нелестно.)")

lang["wtf.rename.start"] = "Ваши вещи пережили кризис самоопределения. Это пройдёт через минуту."
variants("wtf.rename",
    "Подозрительная штуковина", "Почти алмаз", "Бабушкина заначка", "Не трогай это", "Квантовый пельмень", "Оно", "Та самая вещь",
    "Носок левый", "Инструмент судьбы", "Улика №7", "Котлета (не котлета)", "Наследство дяди Стива", "Очень важный мусор",
    "Ничего особенного", "Секретный огурец", "Бывшая гордость", "Штука, о которой не говорят", "Запасной запас",
    "Предмет искусства", "Чья-то совесть", "Кирпич настроения", "Талисман неудачи", "Пакет с пакетами", "Это был подарок")

variants("wtf.trees", "Дерево только что отрыгнуло?", "Вы тоже это слышали?", "Из ствола донеслось: «Занято».",
         "Лес шепчет. Лес несёт чушь.", "Возможно, рубить именно это дерево не стоит.")
lang["wtf.rain"] = "Местами ожидаются осадки в виде кур."
lang["wtf.parcel.label"] = "Посылка (не открывать, это не коробка)"
variants("wtf.parcel", "Вам посылка. Отправитель: вы из будущего.", "Курьер не дождался. Курьера не было.",
         "С неба что-то падает. Распишитесь.", "Наложенный платёж: ваше спокойствие.")

lang["wtf.fake.format"] = "%s получил достижение [%s]"
variants("wtf.fake", "Дышал", "Посмотрел налево", "Был замечен курицей", "Подумал о лаве", "Держал предмет", "Почти не упал",
         "Мастер стояния", "Не нашёл алмазы", "Вежливый копатель", "Заподозрил неладное", "Пережил вторник", "Существовал с энтузиазмом")

lang["wtf.narrator.format"] = "<Голос за кадром> %s"
lang["wtf.narrator.start"] = "<Голос за кадром> А теперь понаблюдаем за этим существом в естественной среде."
lang["wtf.narrator.end"] = "<Голос за кадром> Финансирование передачи прекращено."
variants("wtf.narrator.water", "Особь намокла. Это не входило в её планы.", "Оно плывёт. Неубедительно, но плывёт.", "Рыбы смотрят с сочувствием.")
variants("wtf.narrator.hurt", "Здоровье особи на исходе. Мы не вмешиваемся.", "Оно ранено и всё равно идёт не домой.", "Природа жестока. Особь — неосторожна.")
variants("wtf.narrator.sneak", "Оно крадётся. Все всё равно его видят.", "Особь приседает. Брачный ритуал?", "Тихо. Оно думает, что незаметно.")
variants("wtf.narrator.run", "Оно бежит. От кого? От ответственности.", "Особь расходует котлеты на скорость.", "Какая прыть. Какая бессмысленность.")
variants("wtf.narrator.item", "Особь сжимает предмет, словно он что-то решает.", "Оно вооружено и растеряно.", "Что оно собирается этим делать? Оно само не знает.")
variants("wtf.narrator.idle", "Оно стоит. Идёт сложный мыслительный процесс.", "Особь смотрит в пустоту. Пустота отворачивается.", "Ничего не происходит. Захватывающе.")

lang["wtf.gravity"] = "Гравитация ушла на обед. Вернётся через 20 секунд."
lang["wtf.size.big"] = "ВЫ ВЫРОСЛИ"
lang["wtf.size.small"] = "вы уменьшились"
lang["wtf.size.subtitle"] = "Это временно. Вероятно."
variants("wtf.hiss", "Показалось.", "Это был не крипер. Это была совесть.", "Крипера нет. Осадок есть.", "Сердце можно вернуть на место.")
lang["wtf.swap"] = "Вы и %s поменялись местами. Претензии не принимаются."

lang["wtf.stick.use"] = "Вас уважают (%s шт.)"
variants("wtf.air", "Вы вдохнули из ведра. Окружающие обеспокоены.", "Ведро всё ещё полно. Не спрашивайте.", "Аромат: металл с нотками безумия.",
         "Лёгкие говорят спасибо. Мозг молчит.", "Зачем?")
variants("wtf.stone", "Ничего не произошло.", "Камень остался камнем.", "Вы почувствовали... нет, показалось.",
         "Древняя сила дремлет. Или её нет.", "Камень не в настроении.", "Эффект настолько тонкий, что отсутствует.")
lang["wtf.prank.refused"] = "Этот игрок вышел из игры в приколы. Уважаем."
lang["wtf.prank.done"] = "За спиной у %s кто-то зашипел."
lang["wtf.prank.self"] = "Вы напугали самого себя. Достойно."
lang["wtf.cushion.placed"] = "%s: сюрприз готов."
lang["wtf.cushion.boom"] = "ПФФФРРРТ! Это был %s. Все слышали."
lang["wtf.feather"] = "Вы чувствуете себя необычайно куриным."

lang["wtf.secret.stone_chicken"] = "Вы показали курице легендарный камень. Она восприняла это лично."
lang["wtf.secret.pig"] = "Свинья и рыба вместе дают авиацию. Наука бессильна."
lang["wtf.secret.witness"] = "Курица всё видела. Курица никому не скажет. Пока."
lang["wtf.secret.cow.format"] = "<Корова-мудрец> %s"
variants("wtf.secret.cow", "Алмаз ищет тот, кто копает. Лаву — тоже.", "Не копай под собой. И под начальником.",
         "Крипер — это просто объятия с осложнениями.", "Ночью прыгай под звёздами семь раз. Я ничего не говорила.",
         "Камень бесполезен. Но покажи его курице...", "Свинья мечтает летать. Помоги ей рыбой.")
lang["wtf.secret.ufo.title"] = "БЛИЗКИЙ КОНТАКТ"
lang["wtf.secret.ufo.subtitle"] = "Вас осмотрели и вернули с чаевыми"

lang.update({
    "wtf.command.status": "Безумие: %s. Интервал: %s–%s с, шанс: %s%%. Активных эффектов: %s.",
    "wtf.command.level": "Уровень безумия: %s",
    "wtf.command.chance": "Шанс события при броске: %s%%",
    "wtf.command.interval": "Интервал между бросками: %s–%s секунд",
    "wtf.command.enabled": "Событие %s включено",
    "wtf.command.disabled": "Событие %s выключено",
    "wtf.command.unknown": "Нет события «%s». Список: /wtf list",
    "wtf.command.failed": "«%s» сейчас невозможно: нет подходящих условий или игрок отказался.",
    "wtf.command.triggered": "Запущено «%s» для %s",
    "wtf.command.stopped": "Порядок восстановлен. Временно.",
    "wtf.command.reloaded": "Настройки перечитаны.",
    "wtf.command.list.on": "[вкл] %s — %s",
    "wtf.command.list.off": "[выкл] %s — %s",
    "wtf.command.optout": "Вы вышли из безумия: случайные события и розыгрыши вас не затронут. Вернуться: /wtf optin",
    "wtf.command.optin": "С возвращением. Курицы скучали.",
})

# ---- достижения ----
ADV = [
    ("root", None, "wtf:rubber_chicken", "Что здесь происходит?!", "Хороший вопрос.", "task"),
    ("why_did_you", "root", "wtf:air_bucket", "Ты зачем это сделал?", "Подышать из ведра", "task"),
    ("chicken_saw", "root", "minecraft:egg", "Курица всё видела", "Совершить злодеяние при свидетеле в перьях", "task"),
    ("feature", "root", "minecraft:command_block", "Это не баг, это фича", "Пережить 10 странностей за один сеанс", "goal"),
    ("trade", "root", "minecraft:emerald", "Выгодная сделка", "Купить что-то у зомби", "task"),
    ("respect", "root", "wtf:authority_stick", "Уважаемый человек", "Добиться почтения сразу четырёх мобов", "task"),
    ("prank", "root", "wtf:whoopee_cushion", "Друг познаётся в приколе", "Разыграть другого игрока", "task"),
    ("stone", "root", "wtf:legendary_stone", "Оно ничего не делает", "Проверить это десять раз", "task"),
    ("boss", "chicken_saw", "wtf:boss_feather", "Петушиный переворот", "Свергнуть Повелительницу Кур", "challenge"),
    ("cow_wisdom", "root", "minecraft:leather", "Мудрость коровы", "???", "goal"),
    ("pig", "root", "minecraft:cod", "Свинья летела", "???", "goal"),
    ("ufo", "root", "minecraft:end_rod", "Мы не одни", "???", "challenge"),
]
for name, parent, icon, title, desc, frame in ADV:
    lang[f"advancements.wtf.{name}.title"] = title
    lang[f"advancements.wtf.{name}.description"] = desc
    display = {
        "icon": {"id": icon, "count": 1},
        "title": {"translate": f"advancements.wtf.{name}.title"},
        "description": {"translate": f"advancements.wtf.{name}.description"},
        "frame": frame,
        "show_toast": True,
        "announce_to_chat": parent is not None,
        "hidden": name in ("cow_wisdom", "pig", "ufo"),
    }
    adv = {"display": display, "criteria": {"done": {"trigger": "minecraft:impossible"}}}
    if parent:
        adv["parent"] = f"wtf:{parent}"
    else:
        display["background"] = "minecraft:gui/advancements/backgrounds/stone"
    dump(DATA / f"advancement/{name}.json", adv)

# Русский текст при любом языке клиента.
for code in ("ru_ru", "en_us"):
    dump(ASSETS / f"lang/{code}.json", lang)

# ---- рецепты ----
RECIPES = {
    "authority_stick": ([" G ", " S ", " S "], {"G": "minecraft:gold_ingot", "S": "minecraft:stick"}),
    "air_bucket": (["F", "B"], {"F": "minecraft:feather", "B": "minecraft:bucket"}),
    "legendary_stone": (["SSS", "SGS", "SSS"], {"S": "minecraft:stone", "G": "minecraft:gold_nugget"}),
    "rubber_chicken": ([" Y ", "SFS"], {"Y": "minecraft:yellow_dye", "S": "minecraft:slime_ball", "F": "minecraft:feather"}),
    "pocket_creeper": (["LGL", "LPL"], {"L": "#minecraft:leaves", "G": "minecraft:green_dye", "P": "minecraft:gunpowder"}),
    "whoopee_cushion": (["WWW", "WFW", "WWW"], {"W": "#minecraft:wool", "F": "minecraft:rotten_flesh"}),
}
for item_id, (pattern, key) in RECIPES.items():
    dump(DATA / f"recipe/{item_id}.json", {"type": "minecraft:crafting_shaped", "category": "misc",
         "pattern": pattern, "key": key, "result": {"id": f"wtf:{item_id}", "count": 1}})

# ---- модели и текстуры (оригинальная пиксельная графика) ----
def canvas():
    im = Image.new("RGBA", (16, 16), (0, 0, 0, 0))
    return im, ImageDraw.Draw(im)
INK = (40, 30, 30, 255)
tex = {}
im, d = canvas(); d.line([(3, 13), (11, 5)], fill=(130, 85, 40, 255), width=2); d.ellipse([9, 1, 14, 6], fill=(250, 205, 60, 255), outline=INK); d.point((11, 3), fill=(255, 250, 200, 255)); tex["authority_stick"] = im
im, d = canvas(); d.polygon([(3, 5), (12, 5), (11, 14), (4, 14)], fill=(170, 175, 185, 255), outline=INK); d.ellipse([3, 3, 12, 7], fill=(190, 235, 255, 255), outline=INK); d.arc([3, 0, 12, 9], 180, 360, fill=INK); d.point([(6, 2), (9, 1), (8, 3)], fill=(120, 200, 255, 255)); tex["air_bucket"] = im
im, d = canvas(); d.polygon([(2, 12), (3, 7), (6, 4), (11, 4), (14, 8), (13, 12), (9, 14), (5, 14)], fill=(135, 135, 140, 255), outline=INK); d.line([(5, 7), (8, 6)], fill=(200, 200, 205, 255)); d.point([(12, 1), (11, 2), (12, 2), (13, 2), (12, 3), (2, 3)], fill=(255, 230, 90, 255)); tex["legendary_stone"] = im
im, d = canvas(); d.ellipse([4, 7, 13, 13], fill=(255, 220, 40, 255), outline=INK); d.ellipse([2, 2, 7, 8], fill=(255, 220, 40, 255), outline=INK); d.point([(4, 4)], fill=INK); d.polygon([(2, 5), (0, 6), (2, 7)], fill=(240, 130, 30, 255)); d.line([(4, 1), (5, 2)], fill=(220, 40, 40, 255)); d.line([(7, 14), (7, 15)], fill=(240, 130, 30, 255)); d.line([(10, 14), (10, 15)], fill=(240, 130, 30, 255)); tex["rubber_chicken"] = im
im, d = canvas(); d.rounded_rectangle([3, 3, 12, 14], radius=2, fill=(60, 65, 75, 255), outline=INK); d.rectangle([5, 7, 10, 12], fill=(90, 190, 80, 255)); d.point([(6, 8), (9, 8), (7, 10), (8, 10), (6, 11), (9, 11)], fill=INK); d.ellipse([6, 4, 9, 6], fill=(220, 50, 50, 255)); d.line([(11, 1), (11, 3)], fill=INK); tex["pocket_creeper"] = im
im, d = canvas(); d.ellipse([1, 4, 11, 13], fill=(220, 70, 110, 255), outline=INK); d.polygon([(10, 7), (15, 5), (15, 12), (10, 10)], fill=(190, 45, 85, 255), outline=INK); d.arc([3, 6, 9, 11], 180, 270, fill=(255, 170, 190, 255)); tex["whoopee_cushion"] = im
im, d = canvas(); d.polygon([(13, 1), (14, 3), (11, 9), (7, 12), (5, 11), (6, 7), (10, 3)], fill=(245, 245, 235, 255), outline=INK); d.line([(2, 14), (12, 3)], fill=(220, 170, 50, 255)); d.point([(12, 2), (13, 2), (12, 3)], fill=(220, 50, 50, 255)); tex["boss_feather"] = im

(ASSETS / "textures/item").mkdir(parents=True, exist_ok=True)
for item_id, image in tex.items():
    image.save(ASSETS / f"textures/item/{item_id}.png")
    parent = "minecraft:item/handheld" if item_id in ("authority_stick", "rubber_chicken") else "minecraft:item/generated"
    dump(ASSETS / f"models/item/{item_id}.json", {"parent": parent, "textures": {"layer0": f"wtf:item/{item_id}"}})
    dump(ASSETS / f"items/{item_id}.json", {"model": {"type": "minecraft:model", "model": f"wtf:item/{item_id}"}})
tex["rubber_chicken"].resize((128, 128), Image.NEAREST).save(ASSETS / "icon.png")

import math

from lib import pow_mod, extended_gcd, is_probable_prime, generate_numbers, baby_step_giant_step, \
    diffie_hellman_key_exchange, ciphers_main, vernam_main, signatures_main
from lib.utils import modinv


def choose_a_b():
    print("Режимы для a,b:")
    print("  1) Ввести a, b с клавиатуры")
    print("  2) Сгенерировать случайные a, b")
    print("  3) Сгенерировать случайные простые a, b (по тесту Ферма)")
    choice = input("Выбор (1/2/3): ").strip()

    if choice == "1":
        a = int(input("Введите a: ").strip())
        b = int(input("Введите b: ").strip())
        limit = None
    else:
        limit_str = input("Максимум для генерации (Enter → 1_000_000): ").strip()
        limit = int(limit_str) if limit_str else 10 ** 6

        if choice == "2":
            a, b = generate_numbers(prime=False, limit=limit)
        elif choice == "3":
            a, b = generate_numbers(prime=True, limit=limit)
        else:
            print("Неверный выбор — перейдём к ручному вводу.")
            a = int(input("Введите a: ").strip())
            b = int(input("Введите b: ").strip())
            limit = None

    return a, b, limit


def choose_p(limit_hint=None):
    s = input("Введите модуль p (или оставьте пустым для автогенерации простого p): ").strip()
    if s:
        p = int(s)
        return p
    # автогенерация простого p (берём первый элемент из пары)
    lim = limit_hint if (limit_hint is not None) else 10 ** 6
    p, _ = generate_numbers(prime=True, limit=lim)
    print(f"Сгенерирован простый p = {p}")
    return p


def show_all(a: int, b: int, p: int):
    print("\n--- РЕЗУЛЬТАТЫ ---")
    print(f"a = {a}, b = {b}, p = {p}")

    # extended_gcd
    g, x, y = extended_gcd(a, b)
    print(f"НОД({a}, {b}) = {g}, x = {x}, y = {y}")
    print(f"Проверка: {a}*({x}) + {b}*({y}) = {a * x + b * y}")

    # сверка gcd
    print("math.gcd:", math.gcd(a, b))

    print(f"{a} простое? {is_probable_prime(a)}")
    print(f"{b} простое? {is_probable_prime(b)}")
    print(f"{p} простое? {is_probable_prime(p)}")

    try:
        if b < 0:
            print("Отрицательная степень обнаружена: вычисляем a^b как (a^{-1})^{|b|} mod p")
            inv = modinv(a % p, p)
            result = pow_mod(inv, -b, p)
            print(f"{a} ^ {b} mod {p} = {result}  (через обратный элемент)")
        else:
            result = pow_mod(a, b, p)
            print(f"{a} ^ {b} mod {p} (pow_mod) = {result}")
            builtin = pow(a, b, p)
            print(f"{a} ^ {b} mod {p} (builtin pow) = {builtin}")
            if result != builtin:
                print("ВНИМАНИЕ: Результаты не совпадают! Нужно дебажить pow_mod.")
    except Exception as exc:
        print("Ошибка при вычислении степени:", exc)
        return

    print("\n--- Поиск дискретного логарифма (BSGS) ---")
    y_val = result % p
    print(f"Ищем x такое, что {a}^x ≡ {y_val} (mod {p})")
    try:
        x_found = baby_step_giant_step(a, y_val, p)
    except Exception as exc:
        print("Во время выполнения baby_step_giant_step произошла ошибка:", exc)
        x_found = None

    if x_found is None:
        print("Решение не найдено (или функция вернула None).")
    else:
        print(f"Найдено решение: x = {x_found}")
        check = pow_mod(a, x_found, p)
        print(f"Проверка: {a}^{x_found} mod {p} = {check} (ожидалось {y_val})")
        if check != y_val:
            print("ВНИМАНИЕ: проверка не пройдена — возможна ошибка в реализации BSGS или в исходных данных.")


def run_mental_poker():
    """Запуск Lab 12: Ментальный покер."""
    from lab12_mental_poker import main
    main()


def run_blind_signature():
    """Запуск Lab 13: Слепая подпись."""
    from lab13_blind_signature import main
    main()


def run_graph_coloring_zkp():
    """Запуск РГР: Zero-Knowledge Proof для раскраски графа."""
    from rgr.graph_coloring_zkp import main
    main()


def main_menu():
    while True:
        print("\n=== Главное меню ===")
        print("1. НОД, возведение в степень, BSGS")
        print("2. Диффи-Хеллман")
        print("3. Шифры (RSA, Shamir, ElGamal)")
        print("4. Шифр Вернама (Lab 7)")
        print("5. Цифровые подписи (Lab 8-11)")
        print("6. Ментальный покер (Lab 12) [GUI]")
        print("7. Слепая подпись для голосования (Lab 13) [GUI]")
        print("8. Zero-Knowledge Proof для раскраски графа (РГР) [GUI]")
        print("9. Выход")

        choice = input("Выбор (1-9): ").strip()

        if choice == "1":
            a, b, limit = choose_a_b()
            p = choose_p(limit)
            show_all(a, b, p)
        elif choice == "2":
            diffie_hellman_key_exchange()
        elif choice == "3":
            ciphers_main()
        elif choice == "4":
            vernam_main()
        elif choice == "5":
            signatures_main()
        elif choice == "6":
            run_mental_poker()
        elif choice == "7":
            run_blind_signature()
        elif choice == "8":
            run_graph_coloring_zkp()
        elif choice == "9":
            print("Выход из программы.")
            break
        else:
            print("Неверный выбор.")


if __name__ == "__main__":
    main_menu()

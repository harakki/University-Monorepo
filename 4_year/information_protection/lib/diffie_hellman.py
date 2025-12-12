import secrets

from .dh import generate_safe_prime, find_primitive_root
from .ferma import is_probable_prime
from .pow_mod import pow_mod


def generate_private_key(p):
    """Генерировать закрытый ключ (случайное число от 1 до p-1)"""
    return secrets.randbelow(p - 1) + 1


def generate_public_key(g, private_key, p):
    """Генерировать открытый ключ"""
    return pow_mod(g, private_key, p)


def compute_shared_secret(other_public_key, my_private_key, p):
    """Вычислить общий секретный ключ"""
    return pow_mod(other_public_key, my_private_key, p)


def diffie_hellman_key_exchange():
    """
    Основная функция для демонстрации обмена ключами по схеме Диффи-Хеллмана.
    Предусматривает различные варианты ввода параметров.
    """
    print("ДИФФИ-ХЕЛЛМАН")

    # Выбор способа получения параметра p
    print("\n1. Параметр p (модуль):")
    print("   1) Ввести p вручную")
    print("   2) Сгенерировать безопасное простое p автоматически")
    p_choice = input("   Выбор (1/2): ").strip()

    if p_choice == "1":
        p = int(input("   Введите p (простое число): ").strip())
        if not is_probable_prime(p):
            print("  p может не быть простым числом")
        # Проверяем, является ли p безопасным простым
        q = (p - 1) // 2
        if is_probable_prime(q):
            print("   p является безопасным простым числом")
        else:
            print("   p не является безопасным простым числом")
    else:
        bit_length = int(input("   Введите битовую длину для p (по умолчанию 256): ") or "256")
        print("   Генерация безопасного простого числа...")
        p, q = generate_safe_prime(bit_length)
        print(f"   Сгенерировано безопасное простое p = {p}")
        print(f"   Соответствующее простое Софи Жермен q = {q}")

    # Выбор способа получения параметра g
    print("\n2. Параметр g (первообразный корень):")
    print("   1) Ввести g вручную")
    print("   2) Сгенерировать g автоматически")
    g_choice = input("   Выбор (1/2): ").strip()

    if g_choice == "1":
        g = int(input("   Введите g: ").strip())
        if 'q' not in locals():
            q = (p - 1) // 2
        if pow_mod(g, q, p) == 1:
            print("  Предупреждение: g может не быть первообразным корнем")
        else:
            print("   g является первообразным корнем")
    else:
        if 'q' not in locals():
            q = (p - 1) // 2
        print("   Поиск первообразного корня...")
        g = find_primitive_root(p, q)
        print(f"   Найден первообразный корень g = {g}")

    print("\n3. Закрытые ключи абонентов:")
    print("   1) Ввести закрытые ключи вручную")
    print("   2) Сгенерировать закрытые ключи автоматически")
    key_choice = input("   Выбор (1/2): ").strip()

    if key_choice == "1":
        X_A = int(input("   Введите закрытый ключ Алисы (X_A): ").strip())
        X_B = int(input("   Введите закрытый ключ Боба (X_B): ").strip())
    else:
        X_A = generate_private_key(p)
        X_B = generate_private_key(p)
        print(f"   Сгенерирован закрытый ключ Алисы X_A = {X_A}")
        print(f"   Сгенерирован закрытый ключ Боба X_B = {X_B}")

    Y_A = generate_public_key(g, X_A, p)
    Y_B = generate_public_key(g, X_B, p)

    print(f"\n   Открытый ключ Алисы Y_A = g^X_A mod p = {Y_A}")
    print(f"   Открытый ключ Боба Y_B = g^X_B mod p = {Y_B}")

    Z_AB = compute_shared_secret(Y_B, X_A, p)
    Z_BA = compute_shared_secret(Y_A, X_B, p)

    print("РЕЗУЛЬТАТЫ ОБМЕНА КЛЮЧАМИ:")

    print(f"\nОбщие параметры системы:")
    print(f"  p = {p}")
    print(f"  g = {g}")

    print(f"\nКлючи Алисы:")
    print(f"  Закрытый ключ X_A = {X_A}")
    print(f"  Открытый ключ Y_A = g^X_A mod p = {Y_A}")

    print(f"\nКлючи Боба:")
    print(f"  Закрытый ключ X_B = {X_B}")
    print(f"  Открытый ключ Y_B = g^X_B mod p = {Y_B}")

    print(f"\nОбщий секретный ключ:")
    print(f"  Вычисленный Алисой: Z_AB = Y_B^X_A mod p = {Z_AB}")
    print(f"  Вычисленный Бобом:   Z_BA = Y_A^X_B mod p = {Z_BA}")

    if Z_AB == Z_BA:
        print(f"\nОбщий секретный ключ = {Z_AB}")
    else:
        print(f"\nkлючи не совпадают")

    print(f"\nПроверка корректности:")
    direct_calc = pow_mod(g, (X_A * X_B) % (p - 1), p)
    print(f"  g^(X_A*X_B) mod p = {direct_calc}")

    if Z_AB == direct_calc:
        print("  Проверка пройдена ")
    else:
        print("  Проверка не пройдена")

    return {
        'p': p, 'g': g,
        'X_A': X_A, 'X_B': X_B,
        'Y_A': Y_A, 'Y_B': Y_B,
        'Z_AB': Z_AB, 'Z_BA': Z_BA,
        'success': Z_AB == Z_BA
    }

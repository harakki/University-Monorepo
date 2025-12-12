import json
import secrets
from pathlib import Path

from .dh import generate_safe_prime, find_primitive_root
from .extended_gcd import extended_gcd
from .ferma import is_probable_prime
from .pow_mod import pow_mod
from .utils import modinv, compute_file_hash, make_sig_filename, write_key_file


# RSA Digital Signature (Lab 8)

def rsa_generate_keys(bit_length=1024):
    """Генерировать ключи RSA"""
    while True:
        p = secrets.randbits(bit_length // 2)
        if p % 2 == 0:
            p += 1
        if is_probable_prime(p):
            break

    while True:
        q = secrets.randbits(bit_length // 2)
        if q % 2 == 0:
            q += 1
        if q != p and is_probable_prime(q):
            break

    n = p * q
    phi = (p - 1) * (q - 1)

    # Открытая экспонента e
    e = 65537
    while extended_gcd(e, phi)[0] != 1:
        e += 2

    # Приватная экспонента d
    d = modinv(e, phi)

    return p, q, n, e, d


def rsa_sign_file(filepath, signature_path, d, n, hash_algo='sha256'):
    """Подписать файл с помощью RSA"""
    file_hash = compute_file_hash(filepath, hash_algo)

    signatures = []
    for byte in file_hash:
        sig = pow_mod(byte, d, n)
        signatures.append(sig)

    signature_data = {
        'algorithm': 'rsa',
        'hash_algo': hash_algo,
        'n': n,
        'e': 65537,
        'signatures': signatures,
        'original_file': str(Path(filepath).name)
    }

    with open(signature_path, 'w') as f:
        json.dump(signature_data, f, indent=2)


def rsa_verify_signature(filepath, signature_path):
    """Проверить подпись RSA"""
    with open(signature_path, 'r') as f:
        signature_data = json.load(f)

    if signature_data['algorithm'] != 'rsa':
        raise ValueError("Неверный алгоритм подписи")

    n = signature_data['n']
    e = signature_data['e']
    signatures = signature_data['signatures']
    hash_algo = signature_data['hash_algo']

    file_hash = compute_file_hash(filepath, hash_algo)

    if len(file_hash) != len(signatures):
        return False

    for byte, sig in zip(file_hash, signatures):
        decrypted = pow_mod(sig, e, n)
        if decrypted != byte:
            return False

    return True


# El-Gamal Digital Signature (Lab 9)

def elgamal_generate_keys(bit_length=256):
    """Генерировать ключи Эль-Гамаля"""
    p, q = generate_safe_prime(bit_length)  # Безопасное простое p = 2q + 1
    g = find_primitive_root(p, q)  # Первообразный корень
    x = secrets.randbelow(p - 2) + 1  # Секретный ключ
    y = pow_mod(g, x, p)  # Открытый ключ
    return p, g, x, y


def elgamal_sign_file(filepath, signature_path, p, g, x, hash_algo='sha256'):
    """Подписать файл с помощью Эль-Гамаля"""
    file_hash = compute_file_hash(filepath, hash_algo)

    signatures = []
    for byte in file_hash:
        m = byte
        while True:
            k = secrets.randbelow(p - 2) + 1
            if extended_gcd(k, p - 1)[0] == 1:
                break

        # r = g^k mod p
        r = pow_mod(g, k, p)
        # s = (m - x*r) * k^(-1) mod (p-1)
        k_inv = modinv(k, p - 1)
        s = ((m - x * r) * k_inv) % (p - 1)

        signatures.append({'r': r, 's': s})

    y = pow_mod(g, x, p)

    signature_data = {
        'algorithm': 'elgamal',
        'hash_algo': hash_algo,
        'p': p,
        'g': g,
        'y': y,
        'signatures': signatures,
        'original_file': str(Path(filepath).name)
    }

    with open(signature_path, 'w') as f:
        json.dump(signature_data, f, indent=2)


def elgamal_verify_signature(filepath, signature_path):
    """Проверить подпись Эль-Гамаля"""
    with open(signature_path, 'r') as f:
        signature_data = json.load(f)

    if signature_data['algorithm'] != 'elgamal':
        raise ValueError("Неверный алгоритм подписи")

    p = signature_data['p']
    g = signature_data['g']
    y = signature_data['y']
    signatures = signature_data['signatures']
    hash_algo = signature_data['hash_algo']

    file_hash = compute_file_hash(filepath, hash_algo)

    if len(file_hash) != len(signatures):
        return False

    for byte, sig_pair in zip(file_hash, signatures):
        m = byte
        r = sig_pair['r']
        s = sig_pair['s']

        # Проверка: y^r * r^s = g^m mod p
        lhs = (pow_mod(y, r, p) * pow_mod(r, s, p)) % p
        rhs = pow_mod(g, m, p)

        if lhs != rhs:
            return False

    return True


# ГОСТ Р 34.10-94 Digital Signature (Lab 10)

def gost_generate_keys(bit_length=256):
    """Генерировать ключи ГОСТ Р 34.10-94"""
    while True:
        q = secrets.randbits(bit_length)
        if q % 2 == 0:
            q += 1
        if is_probable_prime(q):
            break

    # Генерация простого p = k * q + 1 (p ~ 2^1024)
    # Для упрощения p = 2 * q + 1 (безопасное простое)
    p = 2 * q + 1
    attempts = 0
    while not is_probable_prime(p) and attempts < 1000:
        q = secrets.randbits(bit_length)
        if q % 2 == 0:
            q += 1
        if is_probable_prime(q):
            p = 2 * q + 1
        attempts += 1

    if not is_probable_prime(p):
        p, q = generate_safe_prime(bit_length)

    # Поиск a (генератор подгруппы порядка q)
    # Для безопасного простого a = g^2 mod p, где g - первообразный корень
    g_root = find_primitive_root(p, q)
    a = pow_mod(g_root, 2, p)
    x = secrets.randbelow(q - 1) + 1  # Секретный ключ (0 < x < q)
    y = pow_mod(a, x, p)  # Открытый ключ y = a^x mod p
    return p, q, a, x, y


def gost_sign_file(filepath, signature_path, p, q, a, x, hash_algo='sha256'):
    """Подписать файл с помощью ГОСТ Р 34.10-94"""
    file_hash = compute_file_hash(filepath, hash_algo)

    signatures = []
    for byte in file_hash:
        m = byte
        if m == 0:
            m = 1  # ГОСТ требует m != 0

        k = secrets.randbelow(q - 1) + 1  # Случайное k (0 < k < q)
        r = pow_mod(a, k, p) % q  # r = (a^k mod p) mod q

        if r == 0:
            k = secrets.randbelow(q - 1) + 1
            r = pow_mod(a, k, p) % q

        s = (x * r + k * m) % q

        if s == 0:
            k = secrets.randbelow(q - 1) + 1
            r = pow_mod(a, k, p) % q
            s = (x * r + k * m) % q

        signatures.append({'r': r, 's': s})

    y = pow_mod(a, x, p)

    signature_data = {
        'algorithm': 'gost',
        'hash_algo': hash_algo,
        'p': p,
        'q': q,
        'a': a,
        'y': y,
        'signatures': signatures,
        'original_file': str(Path(filepath).name)
    }

    with open(signature_path, 'w') as f:
        json.dump(signature_data, f, indent=2)


def gost_verify_signature(filepath, signature_path):
    """Проверить подпись ГОСТ Р 34.10-94"""
    with open(signature_path, 'r') as f:
        signature_data = json.load(f)

    if signature_data['algorithm'] != 'gost':
        raise ValueError("Неверный алгоритм подписи")

    p = signature_data['p']
    q = signature_data['q']
    a = signature_data['a']
    y = signature_data['y']
    signatures = signature_data['signatures']
    hash_algo = signature_data['hash_algo']

    file_hash = compute_file_hash(filepath, hash_algo)

    if len(file_hash) != len(signatures):
        return False

    for byte, sig_pair in zip(file_hash, signatures):
        m = byte
        if m == 0:
            m = 1

        r = sig_pair['r']
        s = sig_pair['s']

        if not (0 < r < q and 0 < s < q):
            return False

        v = modinv(m, q)  # v = m^(-1) mod q
        z1 = (s * v) % q  # z1 = s * v mod q
        z2 = (-r * v) % q  # z2 = -r * v mod q
        u = (pow_mod(a, z1, p) * pow_mod(y, z2, p) % p) % q

        if u != r:
            return False

    return True


# FIPS 186 / DSA Digital Signature (Lab 11)

def dsa_generate_keys(L=1024, N=160):
    """
    Генерация ключей для DSA (FIPS 186).
    
    Args:
        L: длина p в битах (должна быть кратна 64, обычно 1024, 2048 или 3072)
        N: длина q в битах (обычно 160, 224 или 256)
    """
    # Для упрощения используем безопасное простое
    # В полной реализации FIPS 186 процесс генерации p и q более сложный

    # Генерируем q (простое N-битное число)
    while True:
        q = secrets.randbits(N)
        if q % 2 == 0:
            q += 1
        if is_probable_prime(q):
            break

    # Генерируем p (простое L-битное число, где p-1 кратно q)
    # Для упрощения используем p = 2*q + 1
    p = 2 * q + 1
    attempts = 0
    while not is_probable_prime(p) and attempts < 100:
        q = secrets.randbits(N)
        if q % 2 == 0:
            q += 1
        if is_probable_prime(q):
            p = 2 * q + 1
        attempts += 1

    if not is_probable_prime(p):
        # Альтернативный подход
        p, q = generate_safe_prime(N)

    # Находим g (генератор подгруппы порядка q)
    h = 2
    while True:
        g = pow_mod(h, (p - 1) // q, p)
        if g > 1:
            break
        h += 1
        if h >= p - 1:
            raise ValueError("Не удалось найти g")

    # Генерируем секретный ключ x (0 < x < q)
    x = secrets.randbelow(q - 1) + 1

    # Вычисляем открытый ключ y = g^x mod p
    y = pow_mod(g, x, p)

    return p, q, g, x, y


def dsa_sign_file(filepath, signature_path, p, q, g, x, hash_algo='sha256'):
    """
    Подпись файла с помощью DSA (FIPS 186).
    
    Args:
        filepath: путь к файлу для подписи
        signature_path: путь для сохранения подписи
        p, q, g, x: параметры DSA
        hash_algo: алгоритм хеширования
    """
    # Вычисляем хеш файла
    file_hash = compute_file_hash(filepath, hash_algo)

    # Подписываем каждый байт хеша
    signatures = []
    for byte in file_hash:
        m = byte
        if m == 0:
            m = 1

        # Выбираем случайное k (0 < k < q)
        while True:
            k = secrets.randbelow(q - 1) + 1

            # Вычисляем r = (g^k mod p) mod q
            r = pow_mod(g, k, p) % q
            if r == 0:
                continue

            # Вычисляем s = k^(-1) * (m + x*r) mod q
            k_inv = modinv(k, q)
            s = (k_inv * (m + x * r)) % q
            if s == 0:
                continue

            break

        signatures.append({'r': r, 's': s})

    # Вычисляем y для проверки
    y = pow_mod(g, x, p)

    # Сохраняем подпись
    signature_data = {
        'algorithm': 'dsa',
        'hash_algo': hash_algo,
        'p': p,
        'q': q,
        'g': g,
        'y': y,
        'signatures': signatures,
        'original_file': str(Path(filepath).name)
    }

    with open(signature_path, 'w') as f:
        json.dump(signature_data, f, indent=2)


def dsa_verify_signature(filepath, signature_path):
    """
    Проверка подписи DSA (FIPS 186).
    
    Args:
        filepath: путь к файлу
        signature_path: путь к файлу подписи
    
    Returns:
        bool: True если подпись верна
    """
    # Загружаем подпись
    with open(signature_path, 'r') as f:
        signature_data = json.load(f)

    if signature_data['algorithm'] != 'dsa':
        raise ValueError("Неверный алгоритм подписи")

    p = signature_data['p']
    q = signature_data['q']
    g = signature_data['g']
    y = signature_data['y']
    signatures = signature_data['signatures']
    hash_algo = signature_data['hash_algo']

    # Вычисляем хеш файла
    file_hash = compute_file_hash(filepath, hash_algo)

    # Проверяем подпись каждого байта
    if len(file_hash) != len(signatures):
        return False

    for byte, sig_pair in zip(file_hash, signatures):
        m = byte
        if m == 0:
            m = 1

        r = sig_pair['r']
        s = sig_pair['s']

        # Проверяем 0 < r < q и 0 < s < q
        if not (0 < r < q and 0 < s < q):
            return False

        # Вычисляем w = s^(-1) mod q
        w = modinv(s, q)

        # Вычисляем u1 = m*w mod q и u2 = r*w mod q
        u1 = (m * w) % q
        u2 = (r * w) % q

        # Вычисляем v = ((g^u1 * y^u2) mod p) mod q
        v = (pow_mod(g, u1, p) * pow_mod(y, u2, p) % p) % q

        # Проверяем v == r
        if v != r:
            return False

    return True


# Интерактивное меню для работы с подписями

def signatures_main():
    """
    Главное меню для работы с цифровыми подписями
    """
    print("\n=== ЦИФРОВЫЕ ПОДПИСИ ===")
    print("1 - RSA: Подписать файл")
    print("2 - RSA: Проверить подпись")
    print("3 - Эль-Гамаль: Подписать файл")
    print("4 - Эль-Гамаль: Проверить подпись")
    print("5 - ГОСТ Р 34.10-94: Подписать файл")
    print("6 - ГОСТ Р 34.10-94: Проверить подпись")
    print("7 - DSA (FIPS 186): Подписать файл")
    print("8 - DSA (FIPS 186): Проверить подпись")

    choice = input("Выберите действие: ").strip()

    if choice == "1":
        # RSA подпись
        filepath = input("Путь к файлу для подписи: ").strip()
        signature_path = input("Путь для сохранения подписи (Enter для автоматического <файл>.sig): ").strip()

        if not signature_path:
            signature_path = make_sig_filename(filepath)

        print("Генерация ключей RSA...")
        p, q, n, e, d = rsa_generate_keys(1024)

        keys_file = signature_path.replace('.sig', '.sig.key')
        write_key_file(keys_file, Path(filepath).name, 'RSA-1024', {
            'p': p,
            'q': q,
            'n': n,
            'e': e,
            'd': d
        })

        print(f"Ключи сохранены в: {keys_file}")

        rsa_sign_file(filepath, signature_path, d, n)
        print(f"Файл подписан: {signature_path}")

    elif choice == "2":
        # RSA проверка
        filepath = input("Путь к файлу: ").strip()
        signature_path = input("Путь к файлу подписи: ").strip()

        result = rsa_verify_signature(filepath, signature_path)
        if result:
            print("✓ Подпись ВЕРНА")
        else:
            print("✗ Подпись НЕВЕРНА")

    elif choice == "3":
        # Эль-Гамаль подпись
        filepath = input("Путь к файлу для подписи: ").strip()
        signature_path = input("Путь для сохранения подписи (Enter для автоматического <файл>.sig): ").strip()

        if not signature_path:
            signature_path = make_sig_filename(filepath)

        print("Генерация ключей Эль-Гамаля...")
        p, g, x, y = elgamal_generate_keys(256)

        keys_file = signature_path.replace('.sig', '.sig.key')
        write_key_file(keys_file, Path(filepath).name, 'ElGamal-256', {
            'p': p,
            'g': g,
            'x': x,
            'y': y
        })

        print(f"Ключи сохранены в: {keys_file}")

        elgamal_sign_file(filepath, signature_path, p, g, x)
        print(f"Файл подписан: {signature_path}")

    elif choice == "4":
        # Эль-Гамаль проверка
        filepath = input("Путь к файлу: ").strip()
        signature_path = input("Путь к файлу подписи: ").strip()

        result = elgamal_verify_signature(filepath, signature_path)
        if result:
            print("✓ Подпись ВЕРНА")
        else:
            print("✗ Подпись НЕВЕРНА")

    elif choice == "5":
        # ГОСТ подпись
        filepath = input("Путь к файлу для подписи: ").strip()
        signature_path = input("Путь для сохранения подписи (Enter для автоматического <файл>.sig): ").strip()

        if not signature_path:
            signature_path = make_sig_filename(filepath)

        print("Генерация ключей ГОСТ Р 34.10-94...")
        p, q, a, x, y = gost_generate_keys(256)

        keys_file = signature_path.replace('.sig', '.sig.key')
        write_key_file(keys_file, Path(filepath).name, 'GOST-R-34.10-94', {
            'p': p,
            'q': q,
            'a': a,
            'x': x,
            'y': y
        })

        print(f"Ключи сохранены в: {keys_file}")

        gost_sign_file(filepath, signature_path, p, q, a, x)
        print(f"Файл подписан: {signature_path}")

    elif choice == "6":
        # ГОСТ проверка
        filepath = input("Путь к файлу: ").strip()
        signature_path = input("Путь к файлу подписи: ").strip()

        result = gost_verify_signature(filepath, signature_path)
        if result:
            print("✓ Подпись ВЕРНА")
        else:
            print("✗ Подпись НЕВЕРНА")

    elif choice == "7":
        # DSA подпись
        filepath = input("Путь к файлу для подписи: ").strip()
        signature_path = input("Путь для сохранения подписи (Enter для автоматического <файл>.sig): ").strip()

        if not signature_path:
            signature_path = make_sig_filename(filepath)

        print("Генерация ключей DSA (FIPS 186)...")
        p, q, g, x, y = dsa_generate_keys()

        keys_file = signature_path.replace('.sig', '.sig.key')
        write_key_file(keys_file, Path(filepath).name, 'DSA-FIPS-186', {
            'p': p,
            'q': q,
            'g': g,
            'x': x,
            'y': y
        })

        print(f"Ключи сохранены в: {keys_file}")

        dsa_sign_file(filepath, signature_path, p, q, g, x)
        print(f"Файл подписан: {signature_path}")

    elif choice == "8":
        # DSA проверка
        filepath = input("Путь к файлу: ").strip()
        signature_path = input("Путь к файлу подписи: ").strip()

        result = dsa_verify_signature(filepath, signature_path)
        if result:
            print("✓ Подпись ВЕРНА")
        else:
            print("✗ Подпись НЕВЕРНА")

    else:
        print("Неверный выбор")


if __name__ == "__main__":
    signatures_main()

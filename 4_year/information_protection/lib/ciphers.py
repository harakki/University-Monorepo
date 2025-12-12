import secrets
from pathlib import Path

from .pow_mod import pow_mod
from .extended_gcd import extended_gcd
from .utils import generate_numbers, modinv, write_header, read_header, write_key_file, make_algo_key_filename
from .ferma import is_probable_prime
from .dh import find_primitive_root, generate_safe_prime


def _int_to_bytes(n, length):
    """Преобразовать целое число в байты"""
    return n.to_bytes(length, "big")


def _bytes_to_int(b):
    """Преобразовать байты в целое число"""
    return int.from_bytes(b, "big")


def _bytes_needed_for_p(p):
    """Вычислить количество байт, необходимых для представления числа p"""
    return (p.bit_length() + 7) // 8 or 1


def generate_keys_rsa(bit_length=512):
    """Генерировать ключи RSA (возвращает: p, q, n, phi, e, d)"""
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

    e = 65537
    while extended_gcd(e, phi)[0] != 1:
        e += 2

    d = modinv(e, phi)

    return p, q, n, phi, e, d


def rsa_encrypt_file(input_path, output_path, n, e):
    """Зашифровать файл с помощью RSA"""
    unit = _bytes_needed_for_p(n)
    block_size = unit - 1

    header = {
        "alg": "rsa",
        "n": n,
        "e": e,
        "unit_bytes": unit,
        "block_size": block_size
    }

    with open(input_path, "rb") as fin, open(output_path, "wb") as fout:
        write_header(fout, header)
        while True:
            chunk = fin.read(block_size)
            if not chunk:
                break

            if len(chunk) < block_size:
                chunk = chunk + b'\x00' * (block_size - len(chunk))

            m = _bytes_to_int(chunk)
            if m >= n:
                raise ValueError("Блок данных слишком большой для выбранного модуля n")

            c = pow_mod(m, e, n)
            out_bytes = _int_to_bytes(c, unit)
            fout.write(out_bytes)


def rsa_decrypt_file(input_path, output_path, d, n=None):
    """Расшифровать файл с помощью RSA"""
    with open(input_path, "rb") as fin:
        header = read_header(fin)
        if header.get("alg") != "rsa":
            raise ValueError("Файл не содержал заголовок RSA")

        n = n or header["n"]
        unit = header["unit_bytes"]
        block_size = header["block_size"]

        with open(output_path, "wb") as fout:
            while True:
                raw = fin.read(unit)
                if not raw:
                    break

                if len(raw) != unit:
                    raise ValueError("Повреждён файл: длина блока не соответствует unit")

                c = _bytes_to_int(raw)
                m = pow_mod(c, d, n)
                out_bytes = _int_to_bytes(m, block_size)
                fout.write(out_bytes)


def generate_keys_shamir(p):
    while True:
        C = secrets.randbelow(p - 3) + 2
        g, _, _ = extended_gcd(C, p - 1)
        if g == 1:
            D = modinv(C, p - 1)
            return C, D


def shamir_encrypt_file(input_path, output_path, p, C_A, D_A, C_B, D_B):
    if p <= 255:
        raise ValueError("p должно быть > 255 для побайтовой обработки")
    unit = _bytes_needed_for_p(p)

    header = {
        "alg": "shamir",
        "p": p,
        "C_A": C_A,
        "D_A": D_A,
        "C_B": C_B,
        "D_B": D_B,
        "unit_bytes": unit,
    }

    with open(input_path, "rb") as fin, open(output_path, "wb") as fout:
        write_header(fout, header)
        while True:
            chunk = fin.read(8192)
            if not chunk:
                break
            out_bytes = bytearray()
            for b in chunk:
                m = b
                x1 = pow_mod(m, C_A, p)
                x2 = pow_mod(x1, C_B, p)
                x3 = pow_mod(x2, D_A, p)
                x4 = pow_mod(x3, D_B, p)
                out_bytes += _int_to_bytes(x4, unit)
            fout.write(out_bytes)


def shamir_decrypt_file(input_path, output_path):
    with open(input_path, "rb") as fin:
        header = read_header(fin)
        if header.get("alg") != "shamir":
            raise ValueError("Файл не содержал заголовок Shamir")
        p = header["p"]
        C_A = header["C_A"]
        D_A = header["D_A"]
        C_B = header["C_B"]
        D_B = header["D_B"]
        unit = header["unit_bytes"]

        with open(output_path, "wb") as fout:
            while True:
                raw = fin.read(unit * 8192)
                if not raw:
                    break
                if len(raw) % unit != 0:
                    raise ValueError("Повреждён файл: длина тела не кратна unit")
                pos = 0
                out = bytearray()
                while pos < len(raw):
                    chunk = raw[pos:pos + unit]
                    pos += unit
                    val = _bytes_to_int(chunk)
                    x1 = pow_mod(val, C_B, p)
                    x2 = pow_mod(x1, C_A, p)
                    x3 = pow_mod(x2, D_B, p)
                    x4 = pow_mod(x3, D_A, p)
                    out.append(x4)
                fout.write(out)


def generate_keys_elgamal(bit_length=256):
    """Генерировать ключи ElGamal"""
    p, q = generate_safe_prime(bit_length)
    g = find_primitive_root(p, q)
    x = secrets.randbelow(p - 3) + 2
    y = pow_mod(g, x, p)
    return p, g, x, y


def elgamal_encrypt_file(input_path, output_path, p, g, y):
    if p <= 255:
        raise ValueError("p должно быть > 255 для побайтовой обработки")
    unit = _bytes_needed_for_p(p)

    header = {
        "alg": "elgamal",
        "p": p,
        "g": g,
        "y": y,
        "unit_bytes": unit,
    }

    with open(input_path, "rb") as fin, open(output_path, "wb") as fout:
        write_header(fout, header)
        while True:
            chunk = fin.read(4096)
            if not chunk:
                break
            out_bytes = bytearray()
            for b in chunk:
                m = b
                k = secrets.randbelow(p - 3) + 2
                a = pow_mod(g, k, p)
                bval = (m * pow_mod(y, k, p)) % p
                out_bytes += _int_to_bytes(a, unit)
                out_bytes += _int_to_bytes(bval, unit)
            fout.write(out_bytes)


def elgamal_decrypt_file(input_path, output_path, x=None):
    with open(input_path, "rb") as fin:
        header = read_header(fin)
        if header.get("alg") != "elgamal":
            raise ValueError("Файл не содержал заголовок ElGamal")
        p = header["p"]
        g = header["g"]
        y = header["y"]
        unit = header["unit_bytes"]

        x_header = header.get("x", None)
        if x is None and x_header is None:
            raise ValueError("Для расшифровки нужен секретный ключ x (в header не найден)")
        if x is None:
            x = x_header

        with open(output_path, "wb") as fout:
            pair_size = unit * 2
            while True:
                raw = fin.read(4096 * pair_size)
                if not raw:
                    break
                if len(raw) % pair_size != 0:
                    raise ValueError("Повреждён файл: длина тела не кратна паре (a,b)")
                pos = 0
                out = bytearray()
                while pos < len(raw):
                    a_bytes = raw[pos:pos + unit]
                    pos += unit
                    b_bytes = raw[pos:pos + unit]
                    pos += unit
                    a = _bytes_to_int(a_bytes)
                    bval = _bytes_to_int(b_bytes)
                    s = pow_mod(a, x, p)
                    s_inv = modinv(s, p)
                    m = (bval * s_inv) % p
                    out.append(m)
                fout.write(out)

def ciphers_main():
    print("Выберите действие:")
    print("1 - Зашифровать файл (Shamir)")
    print("2 - Расшифровать файл (Shamir)")
    print()
    print("3 - Зашифровать файл (ElGamal)")
    print("4 - Расшифровать файл (ElGamal)")
    print()
    print("5 - Зашифровать файл (RSA)")
    print("6 - Расшифровать файл (RSA)")
    print()
    choice = input("Ваш выбор: ").strip()

    if choice == "1":
        in_file = input("Путь к входному файлу: ").strip()
        out_file = input("Путь к выходному зашифрованному файлу: ").strip()
        mode = input("1 - вручную задать параметры p,C_A,D_A,C_B,D_B; 2 - сгенерировать: ").strip()
        if mode == "1":
            p = int(input("p (>255): "))
            C_A = int(input("C_A: "))
            D_A = int(input("D_A: "))
            C_B = int(input("C_B: "))
            D_B = int(input("D_B: "))
        else:
            p, _ = generate_numbers(prime=True, limit=10 ** 6)
            C_A, D_A = generate_keys_shamir(p)
            C_B, D_B = generate_keys_shamir(p)
            print(f"Сгенерировано p={p}, C_A={C_A}, D_A={D_A}, C_B={C_B}, D_B={D_B}")
            # Сохранить приватные параметры рядом с исходным файлом: <basename>.shamir.key
            try:
                key_file = make_algo_key_filename(in_file, 'shamir')
                write_key_file(key_file, Path(in_file).name, 'Shamir', {
                    'p': p,
                    'C_A': C_A,
                    'D_A': D_A,
                    'C_B': C_B,
                    'D_B': D_B
                })
                print(f"Параметры Shamir сохранены в: {key_file}")
            except Exception:
                pass
        shamir_encrypt_file(in_file, out_file, p, C_A, D_A, C_B, D_B)
        print("Готово.")

    elif choice == "2":
        in_file = input("Путь к зашифрованному файлу (Shamir): ").strip()
        out_file = input("Куда сохранить расшифрованный файл: ").strip()
        shamir_decrypt_file(in_file, out_file)
        print("Готово.")

    elif choice == "3":
        in_file = input("Путь к входному файлу: ").strip()
        out_file = input("Путь к выходному зашифрованному файлу: ").strip()
        mode = input("1 - вручную задать параметры p,g,x(Боба); 2 - сгенерировать: ").strip()
        if mode == "1":
            p = int(input("p (>255): "))
            g = int(input("g: "))
            x = int(input("x (секрет Боба): "))
            y = pow_mod(g, x, p)
        else:
            p, g, x, y = generate_keys_elgamal()
            print(f"Сгенерировано p={p}, g={g}, x={x}, y={y}")
            # Сохранить ключи ElGamal рядом с исходным файлом: <basename>.elgamal.key
            try:
                key_file = make_algo_key_filename(in_file, 'elgamal')
                write_key_file(key_file, Path(in_file).name, 'ElGamal-256', {
                    'p': p,
                    'g': g,
                    'x': x,
                    'y': y
                })
                print(f"Ключи ElGamal сохранены в: {key_file}")
            except Exception:
                pass
        save_x = input("Сохранить секрет x внутри зашифрованного файла? (y/N): ").strip().lower() == "y"
        if save_x:
            unit = _bytes_needed_for_p(p)
            header = {
                "alg": "elgamal",
                "p": p,
                "g": g,
                "y": y,
                "x": x,
                "unit_bytes": unit,
            }
            with open(in_file, "rb") as fin, open(out_file, "wb") as fout:
                write_header(fout, header)
                while True:
                    chunk = fin.read(4096)
                    if not chunk:
                        break
                    out_bytes = bytearray()
                    for b in chunk:
                        m = b
                        k = secrets.randbelow(p - 3) + 2
                        a = pow_mod(g, k, p)
                        bval = (m * pow_mod(y, k, p)) % p
                        out_bytes += _int_to_bytes(a, unit)
                        out_bytes += _int_to_bytes(bval, unit)
                    fout.write(out_bytes)
            print("Зашифровано (x сохранён в header).")
        else:
            elgamal_encrypt_file(in_file, out_file, p, g, y)
            print("Зашифровано (x НЕ сохранён).")

    elif choice == "4":
        in_file = input("Путь к зашифрованному файлу (ElGamal): ").strip()
        out_file = input("Куда сохранить расшифрованный файл: ").strip()
        need_x = input("Если в header не сохранён x, введите x (Enter — если x сохранён): ").strip()
        x = int(need_x) if need_x != "" else None
        elgamal_decrypt_file(in_file, out_file, x=x)
        print("Готово.")

    elif choice == "5":
        in_file = input("Путь к входному файлу: ").strip()
        out_file = input("Путь к выходному зашифрованному файлу: ").strip()
        mode = input("1 - вручную задать параметры p,q,e; 2 - сгенерировать: ").strip()

        if mode == "1":
            p = int(input("p: "))
            q = int(input("q: "))
            e = int(input("e: "))
            n = p * q
            phi = (p - 1) * (q - 1)
            d = modinv(e, phi)
            print(f"Вычислены параметры: n={n}, phi={phi}, d={d}")
        else:
            p, q, n, phi, e, d = generate_keys_rsa()
            print(f"Сгенерировано p={p}, q={q}, n={n}, phi={phi}, e={e}, d={d}")

        # сохраняем файл ключей рядом с исходным файлом: <basename>.rsa.key
        key_filename = make_algo_key_filename(in_file, 'rsa')
        write_key_file(key_filename, Path(in_file).name, 'RSA-512', {
            'n': n,
            'e': e,
            'd': d,
            'p': p,
            'q': q,
            'phi': phi
        })

        print("=" * 60)
        print("АВТОМАТИЧЕСКИ СОЗДАН ФАЙЛ С КЛЮЧАМИ:")
        print(f"→ {key_filename} ←")
        print("СОХРАНИТЕ ЭТОТ ФАЙЛ ДЛЯ РАСШИФРОВКИ!")
        print("=" * 60)

        rsa_encrypt_file(in_file, out_file, n, e)
        print("Шифрование завершено.")

    elif choice == "6":
        in_file = input("Путь к зашифрованному файлу (RSA): ").strip()
        out_file = input("Куда сохранить расшифрованный файл: ").strip()

        # Сначала попробовать найти стандартный файл ключа
        # по умолчанию ищем файл рядом с исходным файлом: <basename>.rsa.key
        key_filename = make_algo_key_filename(in_file, 'rsa')
        if not Path(key_filename).exists():
            # Искать старые файлы ключей
            key_files = list(Path('.').glob('*.key'))
            key_files.extend(Path('.').glob('rsa_keys_*.txt'))

            if key_files:
                print("Найдены файлы ключей:")
                for i, key_file in enumerate(key_files, 1):
                    print(f"{i} - {key_file.name}")
                print("0 - Ввести ключ вручную")
                print("Enter - использовать первый файл")

                key_choice = input("Выберите файл ключей: ").strip()
                if key_choice == "":
                    key_filename = key_files[0]
                elif key_choice == "0":
                    key_filename = None
                else:
                    try:
                        key_filename = key_files[int(key_choice) - 1]
                    except (ValueError, IndexError):
                        print("Неверный выбор, введите ключ вручную")
                        key_filename = None
            else:
                print("Файлы ключей не найдены")
                key_filename = None

        if key_filename and Path(key_filename).exists():
            try:
                from .utils import read_key_file
                key_data = read_key_file(key_filename)
                keys = key_data['keys']

                d = keys.get('d')
                n = keys.get('n')

                if d is not None and n is not None:
                    print(f"Прочитаны ключи из файла: {key_filename}")
                    print(f"Алгоритм: {key_data['headers'][1] if len(key_data['headers']) > 1 else 'RSA'}")
                else:
                    print("Не удалось найти ключи в файле")
                    d = int(input("Введите секретный ключ d: "))
                    n_input = input("Введите n (Enter - из заголовка): ").strip()
                    n = int(n_input) if n_input else None
            except Exception as e:
                print(f"Ошибка чтения файла ключей: {e}")
                d = int(input("Введите секретный ключ d: "))
                n_input = input("Введите n (Enter - из заголовка): ").strip()
                n = int(n_input) if n_input else None
        else:
            d = int(input("Введите секретный ключ d: "))
            n_input = input("Введите n (Enter - из заголовка): ").strip()
            n = int(n_input) if n_input else None

        rsa_decrypt_file(in_file, out_file, d, n)
        print("Расшифровка завершена.")

    else:
        print("Неправильный выбор.")


if __name__ == "__main__":
    ciphers_main()

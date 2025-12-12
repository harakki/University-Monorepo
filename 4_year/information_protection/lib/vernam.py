import hashlib
import secrets
from pathlib import Path

from .diffie_hellman import generate_safe_prime, find_primitive_root, generate_private_key, compute_shared_secret
from .pow_mod import pow_mod
from .utils import write_header, read_header, write_key_file, make_algo_key_filename


def _derive_key_from_shared_secret(shared_secret, length):
    """Получить ключ из общего секрета Диффи-Хеллмана"""
    if length == 0:
        return b""

    # Приводим shared_secret к байтам
    if isinstance(shared_secret, int):
        # минимум 1 байт
        byte_len = (shared_secret.bit_length() + 7) // 8 or 1
        shared_bytes = shared_secret.to_bytes(byte_len, byteorder='big')
    elif isinstance(shared_secret, bytes):
        shared_bytes = shared_secret
    else:
        # Строго: попытка привести к строке, затем к байтам
        shared_bytes = str(shared_secret).encode('utf-8')

    key_material = bytearray()
    counter = 0
    while len(key_material) < length:
        ctr_bytes = counter.to_bytes(4, byteorder='big')
        digest = hashlib.sha256(shared_bytes + ctr_bytes).digest()
        key_material.extend(digest)
        counter += 1

    return bytes(key_material[:length])


def vernam_encrypt_file(input_path, output_path, key=None, use_dh=False, p=None, g=None, private_key=None):
    """Зашифровать файл шифром Вернама"""
    with open(input_path, "rb") as f:
        plaintext = f.read()

    file_size = len(plaintext)

    if use_dh:
        if p is None or g is None:
            p, q = generate_safe_prime(256)
            g = find_primitive_root(p, q)

        if private_key is None:
            private_key = generate_private_key(p)

        public_key = pow_mod(g, private_key, p)
        other_private = generate_private_key(p)
        other_public = pow_mod(g, other_private, p)
        shared_secret = compute_shared_secret(other_public, private_key, p)

        # Генерация ключа из общего секрета
        key = _derive_key_from_shared_secret(shared_secret, file_size)

        dh_params = {
            'use_dh': True,
            'p': p,
            'g': g,
            'public_key': public_key,
            'other_public': other_public,
            'private_key': private_key
        }
    else:
        # Генерация случайного ключа если он не передан
        if key is None:
            key = secrets.token_bytes(file_size)
        elif len(key) < file_size:
            # Расширение ключа, если он меньше файла
            key = key * (file_size // len(key) + 1)
            key = key[:file_size]

        dh_params = {'use_dh': False, 'key': key}

    # XOR шифрование 
    ciphertext = bytes(p ^ k for p, k in zip(plaintext, key))

    header = {
        'alg': 'vernam',
        'file_size': file_size,
    }

    if use_dh:
        header['use_dh'] = True
        header['p'] = dh_params['p']
        header['g'] = dh_params['g']
        header['public_key'] = dh_params['public_key']
        header['other_public'] = dh_params['other_public']
    else:
        header['use_dh'] = False

    with open(output_path, "wb") as f:
        write_header(f, header)
        f.write(ciphertext)

    return dh_params


def vernam_decrypt_file(input_path, output_path, key=None, private_key=None):
    """Расшифровать файл, зашифрованный шифром Вернама"""
    with open(input_path, "rb") as f:
        header = read_header(f)

        if header.get('alg') != 'vernam':
            raise ValueError("Файл не содержит заголовок Vernam")

        ciphertext = f.read()

    file_size = header['file_size']

    if header.get('use_dh'):
        p = header['p']
        other_public = header['other_public']

        if private_key is None:
            raise ValueError("Для расшифровки файла с DH нужен приватный ключ")

        shared_secret = compute_shared_secret(other_public, private_key, p)
        key = _derive_key_from_shared_secret(shared_secret, file_size)
    else:
        if key is None:
            raise ValueError("Для расшифровки файла без DH нужен ключ")

        if len(key) < file_size:
            # Расширение ключа, если он меньше файла
            key = key * (file_size // len(key) + 1)
            key = key[:file_size]

    # XOR дешифрование
    plaintext = bytes(c ^ k for c, k in zip(ciphertext, key))

    with open(output_path, "wb") as f:
        f.write(plaintext)


def vernam_main():
    print("\n=== ШИФР ВЕРНАМА ===")
    print("1 - Зашифровать файл (случайный ключ)")
    print("2 - Зашифровать файл (Диффи-Хеллман)")
    print("3 - Расшифровать файл")

    choice = input("Выберите действие: ").strip()
    key = None

    if choice == "1":
        # Шифрование со случайным ключом
        input_file = input("Путь к входному файлу: ").strip()
        output_file = input("Путь к выходному зашифрованному файлу: ").strip()

        params = vernam_encrypt_file(input_file, output_file, use_dh=False)

        # Сохранить ключ ключ рядом с исходным файлом: <basename>.vernam.key
        key_file = make_algo_key_filename(input_file, 'vernam')
        # Преобразовать байты ключа в hex для сохранения
        key_hex = params['key'].hex()
        write_key_file(key_file, Path(input_file).name, 'Vernam-OTP', {
            'key_hex': key_hex,
            'key_length': len(params['key'])
        })

        print(f"Файл зашифрован: {output_file}")
        print(f"Ключ сохранён в: {key_file}")
        print("ВНИМАНИЕ: Сохраните файл ключа для расшифровки!")

    elif choice == "2":
        # Шифрование с Диффи-Хеллманом
        input_file = input("Путь к входному файлу: ").strip()
        output_file = input("Путь к выходному зашифрованному файлу: ").strip()

        print("\nГенерация параметров Диффи-Хеллмана...")
        params = vernam_encrypt_file(input_file, output_file, use_dh=True)

        # Сохранить параметры DH
        dh_file = make_algo_key_filename(input_file, 'vernam-dh')
        write_key_file(dh_file, Path(input_file).name, 'Vernam-DH-256', {
            'p': params['p'],
            'g': params['g'],
            'public_key': params['public_key'],
            'other_public': params['other_public'],
            'private_key': params['private_key']
        })

        print(f"Файл зашифрован: {output_file}")
        print(f"Параметры DH сохранены в: {dh_file}")
        print("ВНИМАНИЕ: Сохраните приватный ключ для расшифровки!")

    elif choice == "3":
        # Расшифровка
        input_file = input("Путь к зашифрованному файлу: ").strip()
        output_file = input("Путь к выходному расшифрованному файлу: ").strip()

        # Проверить тип файла по заголовку
        with open(input_file, "rb") as f:
            header = read_header(f)

        if header.get('use_dh'):
            # Нужен приватный ключ DH
            key_file = input_file + ".key"
            
            if Path(key_file).exists():
                print(f"Найден файл ключа: {key_file}")
                from .utils import read_key_file
                key_data = read_key_file(key_file)
                private_key = key_data['keys'].get('private_key')
                
                if private_key is None:
                    private_key = int(input("Введите ваш приватный ключ: ").strip())
            else:
                # Попробовать найти старый .dh файл
                dh_file = input_file + ".dh"
                if Path(dh_file).exists():
                    print(f"Найден старый файл параметров DH: {dh_file}")
                    with open(dh_file, "r") as f:
                        lines = f.readlines()
                        private_key = None
                        for line in lines:
                            if "приватный ключ" in line.lower():
                                private_key = int(line.split("=")[1].strip())
                                break
                    
                    if private_key is None:
                        private_key = int(input("Введите ваш приватный ключ: ").strip())
                else:
                    private_key = int(input("Введите ваш приватный ключ: ").strip())

            vernam_decrypt_file(input_file, output_file, private_key=private_key)
        else:
            # Нужен ключ
            key_file = make_algo_key_filename(input_file, 'vernam')
            key = None
            if Path(key_file).exists():
                print(f"Найден файл ключа: {key_file}")
                from .utils import read_key_file
                key_data = read_key_file(key_file)
                key_hex = key_data['keys'].get('key_hex')

                if key_hex:
                    key = bytes.fromhex(key_hex)
                else:
                    # Старый формат - бинарный ключ
                    with open(key_file, "rb") as f:
                        key = f.read()
            else:
                key_path = input("Путь к файлу ключа: ").strip()
                with open(key_path, "rb") as f:
                    key = f.read()

            vernam_decrypt_file(input_file, output_file, key=key)

        print(f"Файл расшифрован: {output_file}")

    else:
        print("Неверный выбор")


if __name__ == "__main__":
    vernam_main()

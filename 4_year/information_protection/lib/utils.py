import hashlib
import json
import random
import struct
from pathlib import Path

from .extended_gcd import extended_gcd
from .ferma import is_probable_prime


def generate_numbers(prime: bool = False, limit: int = 10 ** 6):
    """
    Генерировать пару чисел a, b.
    
    Args:
        prime: флаг для генерации простых чисел (с помощью теста Ферма)
        limit: верхняя граница для генерации чисел
    Returns:
        tuple: (a, b)
    """
    if prime:
        def get_prime():
            while True:
                n = random.randint(2, limit)
                if is_probable_prime(n):
                    return n
        return get_prime(), get_prime()
    else:
        return random.randint(2, limit), random.randint(2, limit)


def modinv(a, m):
    """Вычислить обратный элемент a по модулю m"""
    g, x, _ = extended_gcd(a, m)
    if g != 1:
        raise ValueError("Обратного элемента не существует")
    return x % m


def compute_file_hash(filepath, algorithm='sha256'):
    """Вычислить хеш файла"""
    h = hashlib.new(algorithm)
    with open(filepath, 'rb') as f:
        while True:
            chunk = f.read(8192)
            if not chunk:
                break
            h.update(chunk)
    return h.digest()


def write_header(f, header_dict):
    """Записать JSON заголовок в файл с префиксом длины"""
    j = json.dumps(header_dict).encode("utf-8")
    f.write(struct.pack(">I", len(j)))
    f.write(j)


def read_header(f):
    """Прочитать JSON заголовок из файла"""
    raw = f.read(4)
    if len(raw) != 4:
        raise EOFError("Файл слишком короткий для чтения заголовка")
    (l,) = struct.unpack(">I", raw)
    j = f.read(l)
    header = json.loads(j.decode("utf-8"))
    return header


def make_sig_filename(original_path):
    """Создать имя файла подписи: <имя_файла>.sig"""
    p = Path(original_path)
    return str(p.with_suffix(p.suffix + '.sig'))


def make_key_filename(original_path):
    """Создать имя файла ключа: <имя_файла>.key"""
    p = Path(original_path)
    return str(p.with_suffix(p.suffix + '.key'))


def make_algo_key_filename(original_path, alg: str):
    """Создать имя файла ключа: <имя_файла>.<alg>.key"""
    p = Path(original_path)
    algorithm = ''.join(c if (c.isalnum() or c in '-_') else '-' for c in alg.lower().replace(' ', '-'))
    new_name = f"{p.stem}.{algorithm}.key"
    return str(p.with_name(new_name))


def write_key_file(path, filename, algorithm, key_values):
    """
    Записать файл ключа в формате:
    
    # filename.key
    # Algorithm: RSA-1024
    key1 = value1
    key2 = value2
    """
    with open(path, 'w') as f:
        f.write(f"# {filename}\n")
        f.write(f"# Algorithm: {algorithm}\n")
        for key, value in key_values.items():
            f.write(f"{key} = {value}\n")


def read_key_file(path):
    """
    Прочитать файл ключа.

    Returns:
        dict: {'headers': [...], 'keys': {key: value, ...}}
    """
    headers = []
    key_values = {}
    
    with open(path, 'r') as f:
        for line in f:
            line = line.strip()
            if not line:
                continue
            if line.startswith('#'):
                headers.append(line[1:].strip())
            elif '=' in line:
                key, value = line.split('=', 1)
                key = key.strip()
                value = value.strip()
                # Попытка преобразовать в int, иначе оставить строкой
                try:
                    value = int(value)
                except ValueError:
                    pass
                key_values[key] = value
    
    return {'headers': headers, 'keys': key_values}


def detect_file_type(filepath):
    """
    Определить тип зашифрованного/подписанного файла по заголовку.
    
    Returns:
        тип файла или None, если не удалось определить
    """
    try:
        # Попробовать прочитать как бинарный файл с JSON заголовком
        with open(filepath, 'rb') as f:
            try:
                header = read_header(f)
                alg = header.get('alg') or header.get('algorithm')
                if alg:
                    return alg
            except (EOFError, json.JSONDecodeError, UnicodeDecodeError):
                pass
        
        # Попробовать прочитать как текстовый файл (.key или .sig)
        with open(filepath, 'r') as f:
            first_line = f.readline().strip()
            if first_line.startswith('#'):
                second_line = f.readline().strip()
                if 'Algorithm:' in second_line:
                    # Это файл ключа в новом формате
                    return 'key'
        
        return None
    except Exception:
        return None

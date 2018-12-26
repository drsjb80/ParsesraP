import socket

from_socket = socket.socket(socket.AF_INET, socket.SOCK_STREAM)
from_socket.bind(('', 50007))

from_socket.listen(1)
conn, addr = from_socket.accept()
print('Connected by', addr)

to_socket = socket.socket(socket.AF_INET, socket.SOCK_STREAM)
to_socket.connect(('localhost', 8000))

while True:
    data = conn.recv(4096)
    print('received:', data)
    if not data:
        print('no data')
        break
    print('sending:', data)
    to_socket.sendall(data)

    print('called recv:')
    data = to_socket.recv(4096)
    conn.sendall(data)

import socket
from zeroconf import ServiceInfo, Zeroconf
import time

def get_local_ip():
    s = socket.socket(socket.AF_INET, socket.SOCK_DGRAM)
    s.connect(("8.8.8.8", 80))
    ip = s.getsockname()[0]
    s.close()
    return ip

ip = get_local_ip()
print(f"Broadcasting Jarvis at {ip}")

info = ServiceInfo(
    "_http._tcp.local.",
    "jarvis._http._tcp.local.",
    addresses=[socket.inet_aton(ip)],
    port=8000,
    properties={"path": "/v1/chat/stream"},
)

zeroconf = Zeroconf()
zeroconf.register_service(info)

try:
    while True:
        time.sleep(1)
except KeyboardInterrupt:
    zeroconf.unregister_service(info)
    zeroconf.close()
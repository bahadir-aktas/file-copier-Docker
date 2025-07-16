from scapy.all import *

packets = sniff(count = 10)

packets.show()
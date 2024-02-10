package com.example.escapingbird.utils;

public class DecodeUtils {

	public static void main(String[] args) throws Exception {
    }

	public static String xCode(String str) {
		try {
			StringBuffer xsb = new StringBuffer();
			byte[] bytes = str.getBytes("utf-8");
			int bLen = bytes.length;
			// System.out.print("原始H=");
			for (int i = 0; i < bLen; i++) {
				byte m1 = (byte) ((i % 7) + 1);
				byte b = bytes[i];
				// System.out.printf("%2x_", b);
				byte hb = (byte) ((b << 4) & 0xf0); // 高位
				byte lb = (byte) ((b >> 4) & 0x0f ^ m1); // 低位
				b = (byte) (hb ^ lb);
				if (hb == 0) {
					xsb.append('0');
					xsb.append(Integer.toHexString(b & 0xff));
				} else {
					xsb.append(Integer.toHexString(b & 0xff));
				}
			}
			// System.out.println();
			return xsb.toString();
		} catch (Exception e) {
			e.printStackTrace();
		}
		return "";
	}

	// 解密
	public static String yCode(String xstr) {
		try {
			byte[] bytes = xstr.getBytes();
			int bLen = bytes.length;
			byte[] ybytes = new byte[bLen>>1];
			// System.out.print("解密H=");
			for (int i = 0, j = 0; i < bLen; i += 2, j++) {
				byte m1 = (byte) ((j % 7) + 1);
				byte b1 = 0, b2 = 0;
				if (bytes[i] >= '0' && bytes[i] <= '9') {
					b1 = (byte) (bytes[i] - '0');
				} else {
					b1 = (byte) (bytes[i] - 'a' + 10);
				}
				if (bytes[i + 1] >= '0' && bytes[i + 1] <= '9') {
					b2 = (byte) (bytes[i + 1] - '0');
				} else {
					b2 = (byte) (bytes[i + 1] - 'a' + 10);
				}
				ybytes[j] = (byte) (((b2 ^ m1 & 0x0f) << 4) ^ b1); // 高位+低位
				// System.out.printf("%x_", ybytes[j]);
			}
			// System.out.println();
			return new String(ybytes, "utf-8");
		} catch (Exception e) {
			e.printStackTrace();
		}
		return "";
	}

}

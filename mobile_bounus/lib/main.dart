import 'dart:convert';
import 'package:flutter/material.dart';
import 'package:http/http.dart' as http;

void main() {
  runApp(const CurrencyConverterApp());
}

class CurrencyConverterApp extends StatelessWidget {
  const CurrencyConverterApp({super.key});

  @override
  Widget build(BuildContext context) {
    return MaterialApp(
      debugShowCheckedModeBanner: false,
      theme: ThemeData(primarySwatch: Colors.blue),
      home: const ConverterScreen(),
    );
  }
}

class ConverterScreen extends StatefulWidget {
  const ConverterScreen({super.key});

  @override
  State<ConverterScreen> createState() => _ConverterScreenState();
}

class _ConverterScreenState extends State<ConverterScreen> {
  final List<String> currencies = [
    'USD', 'EUR', 'GBP', 'JPY', 'CAD', 'AUD', 'EGP', 'SAR', 'AED', 'KWD'
  ];
  
  String fromCurrency = 'USD';
  String toCurrency = 'EGP';
  double amount = 0.0;
  String result = "";
  
  final TextEditingController _amountController = TextEditingController();

  Future<void> convertCurrency() async {
    if (_amountController.text.isEmpty) return;

    setState(() {
      result = "Calculating...";
    });

    try {
      final url = Uri.parse('https://open.er-api.com/v6/latest/$fromCurrency');
      final response = await http.get(url);

      if (response.statusCode == 200) {
        final data = json.decode(response.body);
        double rate = (data['rates'][toCurrency] as num).toDouble();
        double total = amount * rate;
        
        setState(() {
          result = "$amount $fromCurrency = ${total.toStringAsFixed(2)} $toCurrency";
        });
      } else {
        setState(() {
          result = "Error: Could not fetch data.";
        });
      }
    } catch (e) {
      setState(() {
        result = "Error: Check internet connection.";
      });
    }
  }

  @override
  Widget build(BuildContext context) {
    return Scaffold(
      appBar: AppBar(title: const Text("Simple Converter")),
      body: Padding(
        padding: const EdgeInsets.all(20.0),
        child: Column(
          mainAxisAlignment: MainAxisAlignment.center,
          children: [
            TextField(
              controller: _amountController,
              keyboardType: TextInputType.number,
              decoration: const InputDecoration(
                labelText: "Enter Amount",
                border: OutlineInputBorder(),
                prefixIcon: Icon(Icons.money),
              ),
              onChanged: (value) {
                amount = double.tryParse(value) ?? 0.0;
              },
            ),
            const SizedBox(height: 20),
            Row(
              mainAxisAlignment: MainAxisAlignment.spaceEvenly,
              children: [
                DropdownButton<String>(
                  value: fromCurrency,
                  items: currencies.map((String value) {
                    return DropdownMenuItem<String>(
                      value: value,
                      child: Text(value),
                    );
                  }).toList(),
                  onChanged: (newValue) {
                    setState(() {
                      fromCurrency = newValue!;
                    });
                  },
                ),
                const Icon(Icons.arrow_forward),
                DropdownButton<String>(
                  value: toCurrency,
                  items: currencies.map((String value) {
                    return DropdownMenuItem<String>(
                      value: value,
                      child: Text(value),
                    );
                  }).toList(),
                  onChanged: (newValue) {
                    setState(() {
                      toCurrency = newValue!;
                    });
                  },
                ),
              ],
            ),
            const SizedBox(height: 30),
            SizedBox(
              width: double.infinity,
              height: 50,
              child: ElevatedButton(
                onPressed: convertCurrency,
                style: ElevatedButton.styleFrom(
                  backgroundColor: Colors.blue,
                  foregroundColor: Colors.white,
                ),
                child: const Text("CONVERT", style: TextStyle(fontSize: 18)),
              ),
            ),
            const SizedBox(height: 30),
            Text(
              result,
              style: const TextStyle(
                fontSize: 24, 
                fontWeight: FontWeight.bold,
                color: Colors.black87
              ),
              textAlign: TextAlign.center,
            ),
          ],
        ),
      ),
    );
  }
}